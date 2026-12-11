import {Package, Microwave, Users, Gauge, type LucideIcon} from "lucide-react"
import { NavLink } from "react-router-dom"
import Tooltip from "./Tooltip"
import { navClass } from "./navStyles"
import ActiveMarker from "./ActiveMarker"


type NavType = { to: string; label: string; icon: LucideIcon }
const NAV: NavType[] = [
  { to: "/", label: "Dashboard", icon: Gauge },
  { to: "/master-item", label: "Master Item", icon: Package },
  { to: "/oven", label: "Oven", icon: Microwave },
  { to: "/team", label: "Team", icon: Users },
]

export default function NavItem() {
  return (
    <>
      {NAV.map(({ to, label, icon: Icon }) => (
        <NavLink
          key={to}
          to={to}
          end={to === "/"}   // "/" would otherwise match every path
          aria-label={label}
          className={({ isActive }) => navClass(isActive)}
        >
          {/* Blue Line for the current active nav */}
          {({ isActive }) => (
            <>
              {isActive && ( <ActiveMarker />)}
              <Icon size={22} />
              <Tooltip text={label} />
            </>
          )}
        </NavLink>
      ))}
    </>
  )
}