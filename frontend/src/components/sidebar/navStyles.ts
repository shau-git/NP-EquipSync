// base look shared by every sidebar icon
const base =
  "group relative flex h-11 w-11 cursor-pointer items-center justify-center rounded-xl transition-colors"

// returns the full className for a nav icon
export const navClass = (isActive: boolean, isOpen = false) =>
  `${base} ${
    isActive
      ? "bg-blue-500/20 text-white"
      : isOpen
      ? "bg-slate-800 text-white"
      : "text-slate-400 hover:bg-slate-800 hover:text-white"
  }`