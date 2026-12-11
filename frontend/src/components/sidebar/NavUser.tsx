import {CircleUser} from "lucide-react"
import type { Dispatch, RefObject, SetStateAction } from 'react'
import Tooltip from "./Tooltip"
import UserMenu from "./UserMenu"
import { navClass } from "./navStyles"
import ActiveMarker from "./ActiveMarker"
import { useLocation } from "react-router-dom"

type UserMenuProps = {
    menuRef: RefObject<HTMLDivElement | null>
    menuOpen: boolean
    setMenuOpen: Dispatch<SetStateAction<boolean>>
}



const NavUser = ({menuRef, setMenuOpen, menuOpen} : UserMenuProps) => {
    const { pathname } = useLocation()              // current URL path, e.g. "/admin/users"
    const isActive = pathname.startsWith("/admin")  // true on any /admin page

    return (
        <div ref={menuRef} className="relative md:border-t md:border-slate-700 md:pt-3">
            <button
                aria-label="Account"
                onClick={() => setMenuOpen((open) => !open)}
                className={navClass(isActive, menuOpen)}
            >
                {isActive && <ActiveMarker />}
                <CircleUser size={24} />
                {!menuOpen && <Tooltip text="Account" />}
            </button>

            {menuOpen && <UserMenu/>}
        </div>
    )
}

export default NavUser 