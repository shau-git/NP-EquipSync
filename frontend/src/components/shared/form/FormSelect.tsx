type Props = {
    label: string
    value: string
    options: readonly string[]
    onChange: (v: string) => void
    required?: boolean
    placeholder?: string
    allowEmpty?: boolean // true = user can choose "None" (for optional fields)
}

const FormSelect = ({
  label, value, options, onChange, required, placeholder = "Select...", allowEmpty,
}: Props) => (
    <label className="block text-sm">
        <span className="mb-1 block text-xs font-semibold uppercase tracking-wide text-slate-500">
            {label} {required && <span className="text-red-500">*</span>}
        </span>
        <select
            value={value}
            onChange={(e) => onChange(e.target.value)}
            className="w-full rounded-xl border border-slate-300 bg-slate-50 px-3 py-2 text-sm outline-none focus:border-blue-400 focus:ring-2 focus:ring-blue-100"
        >
            {/* required: placeholder can't be re-picked. optional: "None" can be picked to clear */}
            <option value="" disabled={!allowEmpty}>
                {allowEmpty ? "None" : placeholder}
            </option>
            {options.map((o) => (
                <option key={o} value={o}>{o}</option>
            ))}
        </select>
    </label>
)

export default FormSelect