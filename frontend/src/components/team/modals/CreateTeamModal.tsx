import { useState } from "react"
import Modal, { ModalFooter } from "../../shared/Modal"
import { X } from "lucide-react"

type Props = { saving: boolean; onClose: () => void; onCreate: (name: string) => void }

const CreateTeamModal = ({ saving, onClose, onCreate }: Props) => {
    const [name, setName] = useState("")
    const trimmed = name.trim()

    // does nothing if empty or already saving
    const submit = () => {
        if (trimmed && !saving) onCreate(trimmed)
    }

    return (
        <Modal title="Create team" onClose={onClose}>
            <div className="relative">
                <input
                    autoFocus
                    value={name}
                    maxLength={50}
                    onChange={(e) => setName(e.target.value)}
                    onKeyDown={(e) => e.key === "Enter" && submit()}
                    className="w-full rounded-xl border border-slate-300 bg-slate-50 py-2 pl-3 pr-9 text-sm outline-none focus:border-blue-400 focus:ring-2 focus:ring-blue-100"
                />
                {name && (
                    <button
                        type="button"
                        aria-label="Clear name"
                        onClick={() => setName("")}
                        className="absolute right-2 top-1/2 -translate-y-1/2 cursor-pointer rounded-full p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
                    >
                        <X size={16} />
                    </button>
                )}
            </div>

            <ModalFooter
                onCancel={onClose}
                onConfirm={submit}
                confirmLabel={saving ? "Creating..." : "Create"}
                disabled={!trimmed || saving}
            />
        </Modal>
    )
}

export default CreateTeamModal