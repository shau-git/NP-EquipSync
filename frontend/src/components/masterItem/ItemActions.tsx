import { Pencil, Trash2 } from "lucide-react"

type Props = { onEdit: () => void; onDelete: () => void }

const ItemActions = ({ onEdit, onDelete }: Props) => (
    <div className="flex items-center gap-2">
        <button
            aria-label="Edit item"
            onClick={onEdit}
            className="cursor-pointer rounded-lg border border-slate-300 p-2 text-slate-600 hover:bg-slate-100"
        >
            <Pencil size={14} />
        </button>
        <button
            aria-label="Delete item"
            onClick={onDelete}
            className="cursor-pointer rounded-lg border border-slate-300 p-2 text-red-600 hover:bg-red-50"
        >
            <Trash2 size={14} />
        </button>
    </div>
)

export default ItemActions