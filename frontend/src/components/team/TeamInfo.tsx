import { UserPlus } from "lucide-react"
import { primaryBtn } from "../shared/buttonStyle"
import type { Team } from "../../redux/team/teamSlice.type"

type Props = { team: Team; canManage: boolean; onAdd: () => void }

const TeamInfo = ({ team, canManage, onAdd }: Props) => {
    const count = team.teamMember.active.length

    return (
        <section className="flex flex-col gap-3 rounded-2xl bg-white p-4 shadow-sm ring-1 ring-slate-200 md:flex-row md:items-center md:justify-between">
            <div className="min-w-0">
                <h3 className="truncate text-lg font-semibold text-slate-800">{team.name}</h3>
                <p className="text-sm text-slate-500">
                    {count} active member{count === 1 ? "" : "s"} · Created by {team.createdBy} on {team.createdDate.toString()}
                </p>
            </div>
            {canManage && (
                <button className={`${primaryBtn} w-full md:w-auto`} onClick={onAdd}>
                    <UserPlus size={16} /> ADD MEMBER
                </button>
            )}
        </section>
    )
}

export default TeamInfo