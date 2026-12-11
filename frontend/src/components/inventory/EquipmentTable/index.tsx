import TableContainer from "../../shared/TableContainer/index"
import type {InventoryRow} from "../inventory.types"
import type {Column} from "../../shared/TableContainer/Table.types"


const EquipmentTable = ({ rows, columns}: { rows: InventoryRow[] , columns: Column<InventoryRow>[] }) => (
  <TableContainer<InventoryRow> rows={rows} columns={columns} customRowKey="inventory-row-" />
);


// const EquipmentTable = ({ rows }: { rows: InventoryRow[] }) => {
//   //const th = "px-4 py-3 text-left text-xs font-semibold uppercase tracking-wide text-slate-500";
//   return (
//     <div className="overflow-hidden rounded-2xl bg-white shadow-sm ring-1 ring-slate-200">
//       <table className="w-full text-sm">
//         <TableHeader columns={inventoryCol} actionLabel="Action" />


//         <tbody className="divide-y divide-slate-100">
//           {rows.map((r) => (
//             <tr key={r.id} className="hover:bg-slate-50">
//               <td className="px-4 py-3"><input type="checkbox" aria-label={`Select ${r.id}`} /></td>
//               <td className="px-4 py-3">
//                 <span className="inline-flex items-center gap-2 text-slate-700">
//                   <span className={`h-2.5 w-2.5 rounded-full ${STATUS_DOT[r.status]}`} />
//                   {r.status}
//                 </span>
//               </td>
//               <td className="px-4 py-3 font-medium text-slate-800">{r.id}</td>
//               <td className="px-4 py-3 text-slate-600">{r.type}</td>
//               <td className="px-4 py-3 text-slate-600">{r.location}</td>
//               <td className="px-4 py-3 text-slate-600">{r.date}</td>
//               <td className="px-4 py-3">
//                 <div className="flex items-center gap-2">
//                   <button className="inline-flex items-center gap-1 rounded-lg border border-slate-300 px-3 py-1.5 text-slate-700 hover:bg-slate-100">
//                     Actions <ChevronDown size={14} />
//                   </button>
//                   <button aria-label={`Delete ${r.id}`} className="rounded-lg p-2 text-slate-400 hover:bg-red-50 hover:text-red-600">
//                     <Trash2 size={16} />
//                   </button>
//                 </div>
//               </td>
//             </tr>
//           ))}
//         </tbody>
//       </table>
//     </div>
//   );
// }

export default EquipmentTable
export type {InventoryRow}