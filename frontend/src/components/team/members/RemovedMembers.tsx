import { useState } from "react"
import { ChevronDown } from "lucide-react"
import type { TeamMember } from "../../../redux/team/teamSlice.type"

const RemovedMembers = ({ members }: { members: TeamMember[] }) => {
  const [open, setOpen] = useState(false)
  if (members.length === 0) return null

    return (
        <section className="rounded-2xl bg-white shadow-sm ring-1 ring-slate-200">
            <button
                onClick={() => setOpen((open) => !open)}
                aria-expanded={open}
                className="flex w-full items-center justify-between px-4 py-3 text-sm font-medium text-slate-600"
            >
                Removed members ({members.length})
                <ChevronDown size={16} className={`transition-transform ${open ? "rotate-180" : ""}`} />
            </button>
            {open && (
                <ul aria-label="removed-member-list" className="divide-y divide-slate-100 border-t border-slate-100">
                {members.map((member) => (
                    <li key={member.userId} className="px-4 py-2.5">
                        <div className="truncate text-sm text-slate-500">{member.name}</div>
                        <div className="truncate text-xs text-slate-400">{member.email}</div>
                    </li>
                ))}
                </ul>
            )}
        </section>
    )
}

export default RemovedMembers