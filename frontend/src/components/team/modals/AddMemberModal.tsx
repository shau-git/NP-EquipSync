import { useMemo, useState } from "react"
import { Check } from "lucide-react"
import Modal, { ModalFooter } from "../../shared/Modal"
import type { User } from "../../../redux/user/usersSlice.type"
import SearchInput from "../../shared/SearchInput"
import { matchesSearch } from "../../../utils/searchName"


type Props = {
    teamName: string
    candidates: User[]            // users who are not active in this team
    saving: boolean
    onClose: () => void
    onAdd: (userId: number) => void
}

const AddMemberModal = ({ teamName, candidates, saving, onClose, onAdd }: Props) => {
    const [query, setQuery] = useState("")
    const [selected, setSelected] = useState<User | null>(null)

    // dropdown results: match name or email
    const results = useMemo(() => {
        // candidates = users who are not in this team yet; keep those matching the typed text
        return candidates.filter(
            (u) => matchesSearch(query, u.name, u.email)
        )
        // recalculate when the candidate list or the typed text changes
    }, [candidates, query])

    return (
        <Modal title={`Add to ${teamName}`} onClose={onClose}>

            <SearchInput autoFocus className="w-full" value={query} onChange={setQuery} />

            <ul className="mt-2 max-h-56 overflow-y-auto rounded-xl ring-1 ring-slate-200">
                {results.length === 0 ? (
                    <li className="p-4 text-center text-sm text-slate-500">No users found</li>
                ) : (
                    results.map((user) => {
                        const isSelected = selected?.userId === user.userId
                        return (
                            <li key={user.userId}>
                                <button
                                    onClick={() => setSelected(user)}
                                    className={`flex w-full items-center justify-between gap-3 px-3 py-2.5 text-left hover:bg-slate-50 ${
                                        isSelected ? "bg-blue-50" : ""
                                    }`}
                                >
                                    <div className="min-w-0">
                                        <div className="truncate text-sm font-medium text-slate-800">{user.name}</div>
                                        <div className="truncate text-xs text-slate-500">{user.email}</div>
                                    </div>
                                    {isSelected && <Check size={16} className="shrink-0 text-blue-600" />}
                                </button>
                            </li>
                        )
                    })
                )}
            </ul>

            <ModalFooter
                onCancel={onClose}
                onConfirm={() => selected && onAdd(Number(selected.userId))}
                confirmLabel={saving ? "Adding..." : "Add"}
                disabled={!selected || saving}
            />
        </Modal>
  )
}

export default AddMemberModal