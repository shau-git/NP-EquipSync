import { Outlet } from "react-router-dom"
import Sidebar from "../components/sidebar/index"
import Topbar from "../components/topbar"


export default function MainLayout() {
  return (
    <div className="flex h-dvh bg-slate-100 text-slate-800">
      <Sidebar />
      <div className="flex min-w-0 flex-1 flex-col">
        <Topbar />
        {/* pb-24 leaves room for the fixed bottom bar on mobile */}
        <main className="flex-1 space-y-4 overflow-y-auto px-4 pb-24 pt-4 md:space-y-5 md:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}