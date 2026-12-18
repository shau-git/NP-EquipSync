import { Search } from "lucide-react"
import {EDITABLE_ROLES, ROLE_META, type Role} from "../roles"
import SearchInput from "../../shared/SearchInput"

type RoleFilter = Role | "ALL"

type SearchAndFilterSectionProp = {
    search: string; 
    setSearch: (e: string) => void, 
    roleFilter: RoleFilter; 
    setRoleFilter: (e:RoleFilter) => void
    input_id: string;
}

const SearchAndFilterSection = ({search, setSearch, roleFilter, setRoleFilter , input_id}: SearchAndFilterSectionProp) => {
    return (
        <section className="flex flex-col gap-3 md:flex-row">

            {/* Search Bar */}
            <SearchInput value={search} onChange={setSearch} input_id={input_id}/>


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