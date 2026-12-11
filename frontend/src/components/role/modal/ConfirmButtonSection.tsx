// import React from 'react'

// type ConfirmButtonSectionProp = {
// 	onClose: () => void;
// 	submit: () => void;
// 	confirming: boolean;
// 	changed: boolean;
// }

// const ConfirmButtonSection = ({onClose, submit, changed, confirming}:ConfirmButtonSectionProp) => {
//     return (
//         <div className="mt-5 flex gap-3">
//             <button
//                 onClick={onClose}
//                 className="cursor-pointer flex-1 rounded-xl border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
//             >
//                 Cancel
//             </button>

//             <button
//                 onClick={submit}
//                 disabled={!changed}
//                 className="cursor-pointer flex-1 rounded-xl bg-slate-800 px-4 py-2.5 text-sm font-medium text-white shadow hover:bg-slate-700 disabled:opacity-50"
//             >
//                 {confirming ? "Confirm & save" : "Save"}
//             </button>
//         </div>
//     )
// }

// export default ConfirmButtonSection