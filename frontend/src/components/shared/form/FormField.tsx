type Props = {
    label: string
    value: string
    onChange: (v: string) => void
    autoFocus?: boolean
    maxLength?: number
    required?: boolean // shows a red * next to the label
}

const FormField = ({ label, value, onChange, autoFocus, maxLength = 100, required }: Props) => (
    <label className="block text-sm">
        <span className="mb-1 block text-xs font-semibold uppercase tracking-wide text-slate-500">
            {label} {required && <span className="text-red-500">*</span>}
        </span>
        <input
            autoFocus={autoFocus}
            value={value}
            maxLength={maxLength}
            onChange={(e) => onChange(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-slate-50 px-3 py-2 text-sm outline-none focus:border-blue-400 focus:ring-2 focus:ring-blue-100"
        />
    </label>
)

export default FormField