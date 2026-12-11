export default function ChartBox({ title }: { title: string }) {
    return (
        <div className="rounded-2xl bg-white p-4 shadow-sm ring-1 ring-slate-200">
            <h3 className="mb-3 text-sm font-medium text-slate-700">{title}</h3>
            <div className="flex h-56 items-center justify-center rounded-xl border-2 border-dashed border-slate-200 text-sm text-slate-400">
                Chart placeholder
            </div>
        </div>
    );
}