import { Plus } from "lucide-react"
import { primaryBtn } from "../shared/buttonStyle"

type Props = { canCreate: boolean; onCreate: () => void }

const TeamHeader = ({ canCreate, onCreate }: Props) => (
    <section className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
        <div>
            <h2 className="text-lg font-semibold md:text-xl">My Teams</h2>
            <p className="text-sm text-slate-500">Teams you belong to</p>
        </div>
        {canCreate && (
            <button className={`${primaryBtn} w-full md:w-auto`} onClick={onCreate}>
                <Plus size={16} /> CREATE TEAM
            </button>
        )}
    </section>
)

export default TeamHeader