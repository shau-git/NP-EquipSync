import type {ReactNode} from "react"
import TableHeader from "./TableHeader"
import TableContent from "./TableContent"
import type {Column} from "./Table.types"

type TableProps<T> = {
    rows: T[];
    columns: Column<T>[];
    customRowKey: string;
    renderActions?: (row: T, id: string) => ReactNode
    showActions?: boolean;
}

const TableContainer = <T,>({ rows, columns, customRowKey, renderActions, showActions=false }: TableProps<T>) => (
  <div className="overflow-scroll rounded-2xl bg-white shadow-sm ring-1 ring-slate-200">
    <table className="w-full text-sm">
      <TableHeader columns={columns} actionLabel="Action" />
      <TableContent rows={rows} columns={columns} customRowKey={customRowKey} showActions={showActions} renderActions={renderActions}/>
    </table>
  </div>
);

export default TableContainer;