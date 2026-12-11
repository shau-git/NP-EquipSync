import type { Column } from "../../shared/TableContainer/Table.types"
import type { TeamMember } from "../../../redux/team/teamSlice.type" 
const teamColumns: Column<TeamMember>[] = [
    { key: "name", header: "Name" },
    { key: "email", header: "Email" },
]

export default teamColumns