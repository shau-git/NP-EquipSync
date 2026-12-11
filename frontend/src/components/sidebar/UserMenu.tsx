import {LogOut, UserCog} from "lucide-react"
import { Link } from "react-router-dom"
import handleLogout from "../../utils/handleLogout"
import {useAppSelector} from "../../redux/hooks"
import { ROLE_META, sortRoles, type Role } from "../role/roles" 

const UserMenu = () => {
    const { user } = useAppSelector((s) => s.auth)
    const isAdmin = user.roles?.includes("ROLE_ADMIN")

    // Fall back to an empty array if user.roles is null/undefined, then exclude "ROLE_OPERATOR" (this is the default role)
    const sortedRoleList: Role[] = sortRoles(user.roles)
    return (
        <div className="absolute bottom-full right-0 z-50 mb-3 w-60 rounded-xl bg-white p-1 shadow-xl ring-1 ring-slate-200 md:bottom-0 md:left-full md:right-auto md:mb-0 md:ml-3">
            {/* Profile header */}
            <div className="flex items-start gap-3 px-3 py-3">
                {/*Circle Icon */}
                <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-slate-800 text-sm font-semibold text-white">
                    {user.name?.charAt(0).toUpperCase()}
                </div>

                <div className="min-w-0">
                    {/* username & email */}
                    <div className="truncate text-sm font-semibold text-slate-800">{user.name}</div>
                    <div className="truncate text-xs text-slate-500">{user.email}</div>
                    
                    {/*User Role */}
                    <div className="mt-2 flex flex-wrap gap-1">
                        {sortedRoleList.map((r) => (
                            <span key={r} className={`rounded-full px-2 py-0.5 text-[11px] font-medium ${ROLE_META[r].badge}`}>
                                {ROLE_META[r].label}
                            </span>
                        ))}
                    </div>
                </div>
            </div>

            <div className="my-1 border-t border-slate-100" />

            {/* Role Management Nav*/}
            {isAdmin && (
                <Link to="/admin/role-management" 
                    className="flex w-full items-center gap-2 rounded-md px-3 py-2 text-sm text-slate-700 hover:bg-slate-100">
                    <UserCog size={16} /> Manage users
                </Link>
            )}

            {/* Logout Button */}
            <button onClick={() => handleLogout()}
                className="flex w-full cursor-pointer items-center gap-2 rounded-md px-3 py-2 text-sm text-red-600 hover:bg-red-50">
                <LogOut size={16} /> Logout
            </button>
        </div>
    )
}

export default UserMenu