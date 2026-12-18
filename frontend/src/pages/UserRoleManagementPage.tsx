import { useMemo, useState, useEffect } from "react"
import {  Pencil } from "lucide-react"
import {toast} from "react-toastify"
import TableContainer from "../components/shared/TableContainer"
import type { Column } from "../components/shared/TableContainer/Table.types"
import RoleBadges from "../components/role/RoleBadges"
import EditRolesModal from "../components/role/modal/index"
import { type Role} from "../components/role/roles"
import type {User} from "../redux/user/usersSlice.type"
import { useAppDispatch, useAppSelector } from "../redux/hooks"
import RoleHeader from "../components/role/header/index"
import SearchAndFilterSection from "../components/role/searchAndFilter/index"
import {clearSaveError, fetchUsers, updateUserRoles} from "../redux/user/usersSlice"
import LoadingScreen from "../components/shared/LoadingScreen"
import EmptyState from "../components/shared/EmptyState"
import { checkPermission } from "../utils/permissions"
import { matchesSearch } from "../utils/searchName"


const userCols: Column<User>[] = [
    { key:"userId", header: "User ID" },
    { key: "name", header: "Name" },
    { key: "email", header: "Email" },
    { key: "roles", header: "Roles", render: (u) => <RoleBadges roles={u.roles} /> },
]

export default function UserRoleManagementPage() {

    const dispatch = useAppDispatch()


    // what the admin typed in the search box
    const [search, setSearch] = useState("")


    // the selected role in the dropdown; "ALL" means no role filter
    const [roleFilter, setRoleFilter] = useState<Role | "ALL">("ALL")


    // the user being edited. null = the modal is closed, a user = the modal is open for that user
    const [selectedUser, setSelectedUser] = useState<User | null>(null)


    // the logged-in admin, from Redux. Renamed to `me` so it isn't confused with the users in the table
    const { user: me } = useAppSelector((s) => s.auth)


    // all user info
    const { userList: users,  status, saving} = useAppSelector((s) => s.users)


    // check if the current user is admin in order to show the action button from the table
    const canManage = checkPermission("manageUserRoles", me?.roles)


    // load users when the page opens
    useEffect(() => {
        dispatch(fetchUsers())
    }, [dispatch])


    // closes the modal and clears any old save error
    const closeModal = () => {
        dispatch(clearSaveError())
        setSelectedUser(null)
    }


    // how many admins exist right now. Used to stop the last admin from being demoted
    const adminCount = users.filter((user) => user.roles.includes("ROLE_ADMIN")).length

 
    // the users shown in the table, after applying the search and the role filter
    // useMemo: only recalculates when the values in the dependency list change, not on every render
    const filtered = useMemo(() => {
        // keep only the users that pass both checks below
        return users.filter(
            (user) =>
                // role check: keep everyone if no role is selected, otherwise only users who have that role
                (roleFilter === "ALL" || user.roles.includes(roleFilter)) &&
                // search check: the name or email (before the "@") must contain the typed text
                matchesSearch(search, user.name, user.email)
        )
    }, [users, search, roleFilter] )// recalculate when the user list, the search text or the role filter changes
    


    // returns the reason why this user's Admin checkbox must be locked, or undefined if it can be changed
    // the result is passed to the modal as lockAdminReason
    const lockAdminReason = (user: User) => {
        if (!user.roles.includes("ROLE_ADMIN")) return undefined    // not an admin, so nothing to protect
        if (user.email === me.email) return "You can't remove your own admin role"   // stops admins locking themselves out
        if (adminCount <= 1) return "At least one admin is required"    // stops removing the last admin
        return undefined                                    // another admin, and others exist: allowed
    }


    // runs when Save is clicked in the modal; receives the roles ticked in the modal (without Operator)
    const handleSave = async (tickedRolesList: Role[]) => {
        if (!selectedUser) return // safety check: no user is being edited, so do nothing

        // filter out the user's roles before editing, without Operator (Operator is never changed from the UI)
        const removeOperatorFromSelectedUser: Role[] = selectedUser.roles.filter((role) => role !== "ROLE_OPERATOR")

        // roles that are ticked now in the EditRoleModal but weren't before -> each one needs a POST request
        const addNewRoleList: Role[] = tickedRolesList.filter((role) => !removeOperatorFromSelectedUser.includes(role))

        // roles that were there before but are unticked now -> each one needs a DELETE request
        const removeRoleList: Role[] = removeOperatorFromSelectedUser.filter((role) => !tickedRolesList.includes(role))

        // sends the requests through the thunk and waits for it to finish
        // `result` is the action Redux Toolkit returns: either "fulfilled" (success) or "rejected" (failure)
        const result = await dispatch(updateUserRoles({ userId: selectedUser.userId, addNewRoleList, removeRoleList }))

        if (updateUserRoles.fulfilled.match(result)) {
            toast.success("Roles updated")
            // every request succeeded: close the modal (the slice already updated the user in the list)
            closeModal()
        } else {
            toast.error(result.payload ?? "Failed to update roles")
            // something failed: the modal stays open and shows saveError.
            // Some requests may have succeeded before the failure, so reload the list
            // to make sure the table shows what the server really has
            dispatch(fetchUsers())
        }
    }

    return (
        <>
            {/* Back + heading */}
            <RoleHeader/>

            {/* Search + role filter */}
            <SearchAndFilterSection search={search} setSearch={setSearch} roleFilter={roleFilter} setRoleFilter={setRoleFilter} input_id="Search-User"/>

            {/* User Table */}
            {status === "loading" && <LoadingScreen  text="Loading users..." />}
            {saving && <LoadingScreen fullScreen={false} text="Saving roles..." />}

            {filtered.length === 0 ? (
                <EmptyState
                    text={search || roleFilter !== "ALL" ? "No users match your search" : "No users yet"}
                />
            ) : (
                <TableContainer
                    rows={filtered}
                    columns={userCols}
                    customRowKey="user-"
                    showActions={canManage}
                    renderActions={(user) => (
                        <button
                            name="edit role"
                            onClick={() => setSelectedUser(user)}
                            className="cursor-pointer inline-flex items-center gap-1.5 rounded-lg border border-slate-300 px-3 py-1.5 text-sm text-slate-700 hover:bg-slate-100"
                        >
                            <Pencil size={14} />
                        </button>
                    )}
                />
            )}

            {/* Edit Role Modal */}
            {selectedUser && (
                <EditRolesModal
                    user={selectedUser}
                    lockAdminReason={lockAdminReason(selectedUser)}
                    onClose={() => setSelectedUser(null)}
                    onSave={handleSave}
                    saving={saving}
                />
            )}
        </>
    )
}