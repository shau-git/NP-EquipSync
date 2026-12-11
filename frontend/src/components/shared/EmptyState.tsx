const EmptyState = ({ text }: { text: string }) => (
    <div className="rounded-2xl bg-white p-8 text-center text-sm text-slate-500 shadow-sm ring-1 ring-slate-200">
        {text}
    </div>
)

export default EmptyState