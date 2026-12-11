import { ArrowLeft } from "lucide-react"
import { useNavigate } from "react-router-dom"

const RoleHeader = () => {
    const navigate = useNavigate()
    // go back, or to the dashboard if the page was opened directly
    // window.history.state?.idx is the position in React Router's history stack;
    // above 0 means there is a previous page inside the app
    // yes -> go back one page, no (e.g. page opened by a direct link) -> go to the dashboard
    const goBack = () => (window.history.state?.idx > 0 ? navigate(-1) : navigate("/"))

    return (
        <section className="flex items-center gap-3">
            <button
                aria-label="Go back"
                onClick={goBack}
                className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-white text-slate-600 shadow-sm ring-1 ring-slate-200 hover:bg-slate-50"
            >
                <ArrowLeft size={18} />
            </button>
            <div>
                <h2 className="text-lg font-semibold md:text-xl">Role Management</h2>
                <p className="text-sm text-slate-500">Manage roles and access</p>
            </div>
      </section>
    )
}

export default RoleHeader