type InventoryRow = { id: string; status: Status; type: string; location: string; date: string };
type Status = "Available" | "In Use" | "Maintenance" | "Fault";

export type {
    InventoryRow,
    Status
}