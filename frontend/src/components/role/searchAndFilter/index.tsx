import { Search } from "lucide-react"
import {EDITABLE_ROLES, ROLE_META, type Role} from "../roles"
import SearchInput from "../../shared/SearchInput"

type RoleFilter = Role | "ALL"

type SearchAndFilterSectionProp = {
    search: string; 
    setSearch: (e: string) => void, 
    roleFilter: RoleFilter; 
    setRoleFilter: (e:RoleFilter) => void
}

const SearchAndFilterSection = ({search, setSearch, roleFilter, setRoleFilter }: SearchAndFilterSectionProp) => {
    return (
        <section className="flex flex-col gap-3 md:flex-row">

            {/* Search Bar */}
            {/* <div className="relative w-full md:w-72">
                <input
                    placeholder="Search name or email"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    className="w-full rounded-full border border-slate-300 bg-white py-2 pl-4 pr-10 text-sm outline-none focus:border-blue-400 focus:ring-2 focus:ring-blue-100"
                />
                <Search size={16} className="absolute right-4 top-1/2 -translate-y-1/2 text-slate-400" />
            </div> */}
            <SearchInput value={search} onChange={setSearch} />


            {/* Filter Role DropDown Button */}
            <select
                value={roleFilter}
                onChange={(e) => setRoleFilter(e.target.value as RoleFilter)}
                className="w-full rounded-full border border-slate-300 bg-white px-4 py-2 text-sm outline-none focus:border-blue-400 focus:ring-2 focus:ring-blue-100 md:w-48"
            >
                <option value="ALL">All roles</option>
                {EDITABLE_ROLES.map((r) => (
                    <option key={r} value={r}>{ROLE_META[r].label}</option>
                ))}
            </select>
      </section>
    )
}

export default SearchAndFilterSection