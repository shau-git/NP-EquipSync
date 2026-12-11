import SummarySection from "../components/inventory/summary";
import ChartSection from "../components/inventory/Chart/ChartSection"
import ButtonSection from "../components/inventory/EquipmentTable/ButtonSection";
import EquipmentTable from "../components/inventory/EquipmentTable";
import type { InventoryRow } from "../components/inventory/EquipmentTable";
import type { Column } from "../components/shared/TableContainer/Table.types";
import type { Status } from "../components/inventory/inventory.types";


/* ---------- Types & data ---------- */
// type InventoryRow = { id: string; status: Status; type: string; location: string; date: string };
// type Status = "Available" | "In Use" | "Maintenance" | "Fault";


const STATUS_DOT: Record<Status, string> = {
  Available: "bg-green-500",
  "In Use": "bg-blue-500",
  Maintenance: "bg-amber-500",
  Fault: "bg-red-500",
};

// inventory rows data
const inventoryRows: InventoryRow[] = [
  { id: "E001-A2", status: "Available", type: "Oven", location: "North Barn", date: "2023-09-15" },
  { id: "E020-B1", status: "In Use", type: "Oven", location: "Field Site B", date: "2023-10-10" },
  { id: "E020-C3", status: "Fault", type: "Oven", location: "Drill Site B", date: "2023-08-15" },
  { id: "E020-D1", status: "Maintenance", type: "Oven", location: "Workshop A", date: "2023-08-10" },
];

// inventory cols data
const inventoryCols: Column<InventoryRow>[] = [
  {
    key: "status",
    header: "Status",
    render: (r) => (
      <span className="inline-flex items-center gap-2 text-slate-700">
        <span className={`h-2.5 w-2.5 rounded-full ${STATUS_DOT[r.status]}`} />
        {r.status}
      </span>
    ),
  },
  { key: "id", header: "ID" },
  { key: "type", header: "Type" },
  { key: "location", header: "Location" },
  { key: "date", header: "Date" },
];




/* ---------- Dashboard pieces ---------- */


// function ChartBox({ title }: { title: string }) {
//   return (
//     <div className="rounded-2xl bg-white p-4 shadow-sm ring-1 ring-slate-200">
//       <h3 className="mb-3 text-sm font-medium text-slate-700">{title}</h3>
//       <div className="flex h-56 items-center justify-center rounded-xl border-2 border-dashed border-slate-200 text-sm text-slate-400">
//         Chart placeholder
//       </div>
//     </div>
//   );
// }

// function EquipmentTable({ rows }: { rows: Row[] }) {
//   const th = "px-4 py-3 text-left text-xs font-semibold uppercase tracking-wide text-slate-500";
//   return (
//     <div className="overflow-hidden rounded-2xl bg-white shadow-sm ring-1 ring-slate-200">
//       <table className="w-full text-sm">
//         <thead className="border-b border-slate-200 bg-slate-50">
//           <tr>
//             <th className={th}><input type="checkbox" aria-label="Select all" /></th>
//             <th className={th}>Status</th>
//             <th className={th}>ID</th>
//             <th className={th}>Type</th>
//             <th className={th}>Location</th>
//             <th className={th}>Date</th>
//             <th className={th}>Action</th>
//           </tr>
//         </thead>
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

/* ---------- App ---------- */
// export default function InventoryPage() {
//   // const [active, setActive] = useState("inventory");
  
//   return (
//     <div className="flex h-screen bg-slate-100 text-slate-800">
//       <Sidebar active={active} onChange={setActive} />

//       <div className="flex min-w-0 flex-1 flex-col">
//         {/* Top bar */}
//         <Topbar/>

//         {/* Content */}
//         <main className="flex-1 space-y-5 overflow-y-auto p-6">
//           <SummarySection/>
//           <ChartSection/>
//           <ButtonSection/>
//           <EquipmentTable rows={inventoryRows} columns={inventoryCols}  />
//         </main>
//       </div>
//     </div>
//   );
// }

export default function InventoryPage() {  
  return (
    <>
      <SummarySection/>
      <ChartSection/>
      <ButtonSection/>
      <EquipmentTable rows={inventoryRows} columns={inventoryCols}  />
    </>
  );
}