import { useEffect, useMemo, useState } from "react"
import { toast } from "react-toastify"
import { useAppDispatch, useAppSelector } from "../redux/hooks"
import {
  addTeamMember, createTeam, fetchMyTeams, removeTeamMember, selectTeam,
} from "../redux/team/teamSlice"
import { fetchUsers } from "../redux/user/usersSlice"
import TableContainer from "../components/shared/TableContainer"
import LoadingScreen from "../components/shared/LoadingScreen"
import EmptyState from "../components/shared/EmptyState"
import SearchInput from "../components/shared/SearchInput"
import TeamHeader from "../components/team/TeamHeader"
import TeamSelector from "../components/team/TeamSelector"
import TeamInfo from "../components/team/TeamInfo"
import EmptyTeams from "../components/team/EmptyTeams"
import MemberActions from "../components/team/members/MemberActions"
import RemovedMembers from "../components/team/members/RemovedMembers"
import CreateTeamModal from "../components/team/modals/CreateTeamModal"
import AddMemberModal from "../components/team/modals/AddMemberModal"
import RemoveMemberModal from "../components/team/modals/RemoveMemberModal"
import teamColumns from "../components/team/members/TeamColumn"
import { checkPermission } from "../utils/permissions"
import type { TeamMember } from "../redux/team/teamSlice.type"
import { matchesSearch } from "../utils/searchName"



export default function TeamPage() {
    const dispatch = useAppDispatch()
    const { user: me } = useAppSelector((state) => state.auth)
    const { teams, selectedId, status, error, saving } = useAppSelector((state) => state.team)
    const { userList: allUsers } = useAppSelector((state) => state.users)

    const [search, setSearch] = useState("")
    const [creating, setCreating] = useState(false)                 // Create modal open?
    const [adding, setAdding] = useState(false)                     // Add modal open?
    const [removing, setRemoving] = useState<TeamMember | null>(null) // member waiting for confirmation

    const team = teams.find((team) => team.teamId === selectedId) ?? null

    // check if the current logged-in user can manage team
    const canCreate = checkPermission("createTeam", me?.roles)
    const canManage = checkPermission("manageTeamMembers", me?.roles)

    // load my teams when the page opens
    useEffect(() => {
        dispatch(fetchMyTeams())
    }, [dispatch])


    // toast if loading failed
    useEffect(() => {
        if (status === "failed" && error) toast.error(error)
    }, [status, error])


    // active members after the search filter
    const filtered = useMemo(() => {
        return (team?.teamMember.active ?? []).filter(
            ((member) => matchesSearch(search, member.name, member.email))
        )
    }, [team, search])


    // users who can still be added = everyone who is not an active member of this team
    const candidates = useMemo(() => {
        const active = team?.teamMember.active ?? []
        return allUsers.filter((user) => !active.some((member) => String(member.userId) === String(user.userId)))
    }, [allUsers, team])


    const handleSelect = (id: number) => {
        dispatch(selectTeam(id))
        setSearch("") // a search for one team shouldn't carry over to another
    }


    const openAdd = () => {
        dispatch(fetchUsers()) // refresh the candidate list
        setAdding(true)
    }


    const handleCreate = async (name: string) => {
        const result = await dispatch(createTeam(name))
        // console.log(result) // OP = teamSlice.tsx's line 39
        if (createTeam.fulfilled.match(result)) {
            toast.success(result.payload.message)
            setCreating(false)
        } else {
            toast.error(result.payload ?? "Failed to create team")
        }
    }


    const handleAdd = async (userId: number) => {
        if (!team) return
        const result = await dispatch(addTeamMember({ teamId: team.teamId, userId }))
        if (addTeamMember.fulfilled.match(result)) {
            toast.success(result.payload.message)
            setAdding(false)
        } else {
            toast.error(result.payload ?? "Failed to add member")
        }
    }


    const handleRemove = async () => {
        if (!team || !removing) return
        const result = await dispatch(removeTeamMember({ teamId: team.teamId, userId: removing.userId }))
        if (removeTeamMember.fulfilled.match(result)) {
            toast.success(result.payload.message)
            setRemoving(null)
        } else {
            toast.error(result.payload ?? "Failed to remove member")
        }
    }


    return (
        <>
            <TeamHeader canCreate={canCreate} onCreate={() => setCreating(true)} />

            {status === "loading" && <LoadingScreen fullScreen={false} text="Loading teams..." />}

            {status === "succeeded" && teams.length === 0 && (
                <EmptyTeams canCreate={canCreate} onCreate={() => setCreating(true)} />
            )}

            {team && (
                <>
                    {teams.length > 1 && (
                        <TeamSelector teams={teams} selectedId={team.teamId} onSelect={handleSelect} />
                    )}
                    <TeamInfo team={team} canManage={canManage} onAdd={openAdd} />
                    <SearchInput value={search} onChange={setSearch} input_id="Search-TeamMember"/>

                    {filtered.length === 0 ? (
                        <EmptyState
                            text={search ? "No members match your search" : "This team has no active members yet"}
                        />
                    ) : (
                        <TableContainer
                            rows={filtered}
                            columns={teamColumns}
                            customRowKey="member-"
                            showActions={canManage}
                            renderActions={(row) => <MemberActions onRemove={() => setRemoving(row)} />}
                        />
                    )}

                    <RemovedMembers members={team.teamMember.removed} />
                </>
            )}

            {creating && (
                <CreateTeamModal saving={saving} onClose={() => setCreating(false)} onCreate={handleCreate} />
            )}

            {adding && team && (
                <AddMemberModal
                    teamName={team.name}
                    candidates={candidates}
                    saving={saving}
                    onClose={() => setAdding(false)}
                    onAdd={handleAdd}
                />
            )}

            {removing && team && (
                <RemoveMemberModal
                    member={removing}
                    teamName={team.name}
                    saving={saving}
                    onClose={() => setRemoving(null)}
                    onConfirm={handleRemove}
                />
            )}
        </>
    )
}