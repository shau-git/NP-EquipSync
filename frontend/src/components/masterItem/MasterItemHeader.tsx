import { Plus } from "lucide-react"
import { primaryBtn } from "../shared/buttonStyle"

type Props = { canManage: boolean; onCreate: () => void }

const MasterItemHeader = ({ canManage, onCreate }: Props) => (
    <section className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
        <div>
            <h2 className="text-lg font-semibold md:text-xl">Master Items</h2>
            <p className="text-sm text-slate-500">All registered items</p>
        </div>
        {canManage && (
            <button className={`${primaryBtn} w-full md:w-auto`} onClick={onCreate}>
                <Plus size={16} /> ADD ITEM
            </button>
        )}
    </section>
)

export default MasterItemHeader