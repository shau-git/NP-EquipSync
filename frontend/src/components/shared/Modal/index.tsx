import { useEffect, type ReactNode } from "react"

type ModalProps = {
    title: string
    onClose: () => void
    children: ReactNode
    size?: "sm" | "md"
}

const Modal = ({ title, onClose, children, size = "md" }: ModalProps) => {
    useEffect(() => {
        const onKey = (e: KeyboardEvent) => e.key === "Escape" && onClose()
        document.addEventListener("keydown", onKey)
        return () => document.removeEventListener("keydown", onKey)
    }, [onClose])

  return (
        <div
            role="dialog"
            aria-modal="true"
            aria-label={title}
            className="fixed inset-0 z-50 flex items-end justify-center bg-black/40 md:items-center md:p-4"
            onMouseDown={(e) => e.target === e.currentTarget && onClose()}
        >
            <div
                className={`max-h-[90dvh] w-full overflow-y-auto rounded-t-2xl bg-white p-5 shadow-xl md:rounded-2xl ${
                size === "sm" ? "md:max-w-sm" : "md:max-w-md"
                }`}
            >
                <div className="mb-4 flex items-center justify-between gap-3">
                    <h2 className="truncate text-lg font-semibold">{title}</h2>
                    <button aria-label="Close" onClick={onClose} className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100">
                        close
                    </button>
                </div>
                {children}
            </div>
        </div>
    )
}

type FooterProps = {
    onCancel: () => void
    onConfirm: () => void
    confirmLabel: string
    disabled?: boolean
    danger?: boolean
}

export const ModalFooter = ({ onCancel, onConfirm, confirmLabel, disabled, danger }: FooterProps) => (
    <div className="mt-5 flex gap-3">
        <button
            onClick={onCancel}
            className="cursor-pointer flex-1 rounded-xl border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
        >
            Cancel
        </button>
        <button
            onClick={onConfirm}
            disabled={disabled}
            className={`cursor-pointer flex-1 rounded-xl px-4 py-2.5 text-sm font-medium text-white shadow disabled:opacity-50 ${
                danger ? "bg-red-600 hover:bg-red-700" : "bg-slate-800 hover:bg-slate-700"
            }`}
        >
            {confirmLabel}
        </button>
    </div>
)

export default Modal