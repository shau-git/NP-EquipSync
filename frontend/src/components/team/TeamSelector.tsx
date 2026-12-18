import type { Team } from "../../redux/team/teamSlice.type"

type Props = { teams: Team[]; selectedId: number; onSelect: (id: number) => void }

const TeamSelector = ({ teams, selectedId, onSelect }: Props) => (
    <div aria-label="team-selector" className="-mx-4 flex gap-2 overflow-x-auto px-4 pb-1 md:mx-0 md:px-0">
        {teams.map((t) => {
            const active = t.teamId === selectedId
            return (
                <button
                    key={t.teamId}
                    onClick={() => onSelect(t.teamId)}
                    aria-pressed={active}
                    className={`cursor-pointer shrink-0 rounded-full px-4 py-2 text-sm font-medium transition-colors ${
                    active
                        ? "bg-slate-800 text-white shadow"
                        : "bg-white text-slate-600 ring-1 ring-slate-200 hover:bg-slate-50"
                    }`}
                >
                    {t.name}
                </button>
            )
        })}
    </div>
)

export default TeamSelector