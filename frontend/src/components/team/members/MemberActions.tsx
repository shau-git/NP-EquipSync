import { UserMinus } from "lucide-react"

type Props = { onRemove: () => void }

const MemberActions = ({ onRemove }: Props) => (
    <button
        onClick={onRemove}
        className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 px-3 py-1.5 text-sm text-red-600 hover:bg-red-50"
    >
        <UserMinus size={14} /> Remove
    </button>
)

export default MemberActions