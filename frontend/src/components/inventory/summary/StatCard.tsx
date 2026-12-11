import {type LucideIcon} from "lucide-react"

export default function StatCard({
  value, label, icon: Icon, color,
}: { value: number; label: string; icon: LucideIcon; color: string }) {
  return (
    <div className="flex items-center justify-between rounded-2xl bg-white p-4 shadow-sm ring-1 ring-slate-200">
      <div>
        <div className="text-3xl font-semibold text-slate-800">{value}</div>
        <div className="mt-1 text-xs font-medium uppercase tracking-wide text-slate-500">{label}</div>
      </div>
      <div className={`flex h-11 w-11 items-center justify-center rounded-xl text-white ${color}`}>
        <Icon size={22} />
      </div>
    </div>
  );
}