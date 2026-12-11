import { Users } from "lucide-react"
import { primaryBtn } from "../shared/buttonStyle"

type Props = { canCreate: boolean; onCreate: () => void }

const EmptyTeams = ({ canCreate, onCreate }: Props) => (
    <div className="rounded-2xl bg-white p-8 text-center shadow-sm ring-1 ring-slate-200">
        <Users size={32} className="mx-auto text-slate-300" />
        <p className="mt-3 text-sm font-medium text-slate-700">You're not in any team yet</p>
        <p className="mt-1 text-sm text-slate-500">
            {canCreate ? "Create a team to get started." : "Ask an engineer to add you to a team."}
        </p>
        {canCreate && (
            <button className={`${primaryBtn} mt-4`} onClick={onCreate}>
                CREATE TEAM
            </button>
        )}
    </div>
)

export default EmptyTeams