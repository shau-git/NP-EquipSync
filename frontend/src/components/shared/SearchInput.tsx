import { Search, X } from "lucide-react"

type Props = {
    value: string
    onChange: (v: string) => void
    placeholder?: string
    className?: string   // wrapper width; the default suits the pages
    autoFocus?: boolean
    input_id: string
}

const SearchInput = ({
    value, 
    onChange, 
    placeholder = "Search name or email",
    className = "w-full md:w-72", 
    autoFocus,
    input_id
}: Props) => (
    <div className={`relative ${className}`}>
        <input
            id={input_id}
            autoFocus={autoFocus}
            placeholder={placeholder}
            value={value}
            onChange={(e) => onChange(e.target.value)}
            onKeyDown={(e) => e.key === "Escape" && value && onChange("")}
            className="w-full rounded-full border border-slate-300 bg-white py-2 pl-4 pr-10 text-sm outline-none focus:border-blue-400 focus:ring-2 focus:ring-blue-100"
        />
        {value ? (
            <button type="button" aria-label="Clear search" onClick={() => onChange("")}
                className="absolute right-2.5 top-1/2 -translate-y-1/2 cursor-pointer rounded-full p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-600">
                <X size={16} />
            </button>
            ) : (
            <Search size={16} className="pointer-events-none absolute right-4 top-1/2 -translate-y-1/2 text-slate-400" />
        )}
    </div>
)

export default SearchInput