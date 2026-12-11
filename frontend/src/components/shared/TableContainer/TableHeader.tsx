import type {Column} from "./Table.types"

// style for table row
const th = "px-4 py-3 text-left text-xs font-bold uppercase tracking-wide text-slate-500";

type TableHeaderProps<T> = {
    columns: Column<T>[];
    actionLabel?: string
};

const TableHeader =<T,> ({columns, actionLabel}: TableHeaderProps<T>) => {
    return (
        <thead className="border-b border-slate-200 bg-slate-50">

            <tr>
                {/* first col is a check box */}
                <th className={th}><input type="checkbox" aria-label="Select all" /></th>
                
                {/* second col onwards are col name */}
                {columns.map(col => (
                    <th className={th} key = {col.key}>{col.header}</th>
                ))}

                {/* last col is action */}
                {actionLabel && <th className={th}>{actionLabel}</th>}
            </tr>
        </thead>
    )
}

export default TableHeader
