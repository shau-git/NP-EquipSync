import { Lock } from "lucide-react"
import {EDITABLE_ROLES, ROLE_META, type Role} from "../roles"

type RoleSelectionProp = {
    tickedRoleList: Role[] ;
    lockAdminReason?: string;
    toggleRoleCheckBox: (selectedRole: Role) => void;
}

const RoleSelection = ({tickedRoleList, lockAdminReason, toggleRoleCheckBox}:RoleSelectionProp) => {
    return (
        <div className="space-y-2">
            {/* Operator: always on, locked */}
            <label className="flex items-start gap-3 rounded-xl bg-slate-50 p-3 opacity-80">
                <input type="checkbox" checked disabled className="mt-1" />

                <div className="flex-1">
                    <div className="flex items-center gap-1.5 text-sm font-medium text-slate-700">
                        Operator <Lock size={12} className="text-slate-400" />
                    </div>
                    <div className="text-xs text-slate-500">Default for everyone</div>
                </div>
            </label>

            {/* Admin, Oven Manager, Engineer */}
            {EDITABLE_ROLES.map((role) => {

                // only the Admin checkbox can ever be locked; Oven Manager and Engineer are always editable
                // lockAdminReason is a string (a reason) or undefined.
                // `!!` turns it into true/false: a non-empty string -> true, undefined -> false.
                // So locked is true only when the page passed in a reason
                // (e.g. "You can't remove your own admin role")
                const locked = role === "ROLE_ADMIN" && !!lockAdminReason

                return (
                <label
                    key={role}
                    className={`flex items-start gap-3 rounded-xl p-3 ring-1 ring-slate-200 ${
                    locked ? "opacity-60" : "cursor-pointer hover:bg-slate-50"
                    }`}
                >
                    {/* Checkbox */}
                    <input
                        type="checkbox"
                        className="mt-1"
                        checked={tickedRoleList.includes(role)}
                        disabled={locked}
                        onChange={() => toggleRoleCheckBox(role)}
                    />
                    {/* Role Description */}
                    <div className="flex-1">
                        <div className="text-sm font-medium text-slate-800">{ROLE_META[role].label}</div>
                        <div className="text-xs text-slate-500">
                            {locked ? lockAdminReason : ROLE_META[role].description}
                        </div>
                    </div>
                </label>
                )
            })}
        </div>
    )
}

export default RoleSelection