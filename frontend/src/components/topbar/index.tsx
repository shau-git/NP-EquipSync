import {Search} from "lucide-react"
const Topbar = () => {
    return (
        <header className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-200 bg-white px-4 py-3 md:px-6">
            <h1 className="text-lg font-semibold tracking-wide md:text-xl">EQUIPSYNC</h1>
            {/* <div className="relative w-full md:w-72">
                <input
                    placeholder="Search"
                    className="w-full rounded-full border border-slate-300 bg-slate-50 py-2 pl-4 pr-10 text-sm outline-none focus:border-blue-400 focus:ring-2 focus:ring-blue-100"
                />
                <Search size={16} className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400" />
            </div> */}
        </header>
    )
}

export default Topbar