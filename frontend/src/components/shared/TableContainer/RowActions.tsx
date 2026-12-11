import { ChevronDown, Trash2 } from "lucide-react"

const RowActions = ({ id }: { id: string }) => (
  <div className="flex items-center gap-2">
    <button className="inline-flex items-center gap-1 rounded-lg border border-slate-300 px-3 py-1.5 text-sm text-slate-700 hover:bg-slate-100">
      Actions <ChevronDown size={14} />
    </button>
    <button aria-label={`Delete ${id}`} className="rounded-lg p-2 text-slate-400 hover:bg-red-50 hover:text-red-600">
      <Trash2 size={16} />
    </button>
  </div>
)

export default RowActions