import type { Column } from "../shared/TableContainer/Table.types"
import type { MasterItem } from "../../redux/masterItem/masterItem.type"
import ItemImage from "./ItemImage"

const masterItemColumns: Column<MasterItem>[] = [
    { key: "itemId", header: "Item ID"},
    { key: "image", header: "Image", render: (i) => <ItemImage src={i.image} alt={i.itemName} /> },
    { key: "code", header: "Code" },
    { key: "itemName", header: "Name" },
    { key: "itemType", header: "Type" },
    { key: "family", header: "Family" },
    // show a dash for null instead of the text "null"
    { key: "color", header: "Color", render: (i) => i.color ?? "-" },
    { key: "inkType", header: "Ink Type", render: (i) => i.inkType ?? "-" },
    { key: "createdBy", header: "Created By"},
    { key: "createdDate", header: "Created Date"}
]

export default masterItemColumns