import { Plus} from "lucide-react";

const btn =
  "inline-flex items-center justify-center gap-2 rounded-xl bg-slate-800 px-4 py-2.5 text-sm font-medium text-white shadow hover:bg-slate-700 md:px-5";

const ButtonSection = () => {
    return (
        // mobile: Add = full width, other two side by side | md+: one row
        <section className="grid grid-cols-2 gap-3 md:flex md:items-center md:justify-between">
            <button className={`${btn} col-span-2 md:col-span-1`}><Plus size={16} /> ADD NEW EQUIPMENT</button>
            <button className={btn}>VIEW REPORTS</button>
            <button className={btn}>BULK RESERVATION</button>
        </section>
    )
}

export default ButtonSection