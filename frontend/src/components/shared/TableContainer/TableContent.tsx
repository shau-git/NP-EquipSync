import type {ReactNode} from "react"
import RowActions from "./RowActions"
import type {Column} from "./Table.types"

type TableConentProps<T> = {
  rows: T[];
  columns: Column<T>[];
  customRowKey: string;      // which field is the unique id
  showActions?: boolean;
  renderActions?: (row: T, id: string) => ReactNode;
};


const TableContent = <T,>({ rows, columns, customRowKey, showActions, renderActions  }: TableConentProps<T>) =>{
    return (
        <tbody className="divide-y divide-slate-100">
            {rows.map((row, i) => {
                
                const id = customRowKey + i 

                return (
                    <tr key={id} className="hover:bg-slate-50">

                        {/*Check box */}
                        <td className="px-4 py-3"><input type="checkbox" aria-label={`Select ${id}`} /></td>

                        {/*data content */}
                        {columns.map((col) => (
                            <td key={col.key} className="px-4 py-3 text-slate-600">
                                {col.render ? col.render(row) : String(row[col.key])}
                            </td>
                        ))}

                        {/*Action & Trash Button */}
                        {showActions && (
                            <td className="px-4 py-3">
                                {renderActions ? renderActions(row, id) : <RowActions id={id} />}
                            </td>
                        )}
                    </tr>
                );
            })}
    </tbody>
    )
} 

export default TableContent