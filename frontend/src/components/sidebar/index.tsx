import { useEffect, useRef, useState } from "react";
import NavItem from "./NavItem"
import NavUser from "./NavUser";

const Sidebar = () => {
  const [menuOpen, setMenuOpen] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  // useEffect for displaying or closing UserMenu
  useEffect(() => {
    const close = (e: MouseEvent) => {
      // Close the menu if a mouse press occurs outside the referenced menu container
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) setMenuOpen(false);
    };

    // Register document-level listener on mount to detect outside clicks
    document.addEventListener("mousedown", close);

    // Clean up the listener when the component unmounts to prevent memory leaks
    return () => document.removeEventListener("mousedown", close);
  }, []);


  return (
    <aside className="fixed inset-x-0 bottom-0 z-40 flex h-16 items-center justify-around bg-slate-900 px-2 md:static md:h-auto md:w-16 md:shrink-0 md:flex-col md:justify-start md:px-0 md:py-4">
      <nav className="contents md:flex md:flex-1 md:flex-col md:items-center md:gap-2">
        <NavItem />
      </nav>

      <NavUser menuRef={menuRef} setMenuOpen={setMenuOpen} menuOpen={menuOpen} />
    </aside>
  );
}

export default Sidebar