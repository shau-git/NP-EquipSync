// the only allowed item types 
export const ITEM_TYPES = ["PHA", "Supply", "Media"] as const
export type ItemType = (typeof ITEM_TYPES)[number] // "PHA" | "Supply" | "Media"


// the allowed colors (replace with your real list)
export const COLORS = [
    "Cyan", 
    "Magenta", 
    "Yellow", 
    "Black", 
    "White", 
    "Photo Black",
    "Light Cyan",
    "Light Magenta",
    "Optimizer",
    "Overcoat"
] as const

export type MasterItem = {
    itemId: number
    code: string
    itemName: string
    itemType: ItemType
    family: string
    color: string | null      // can be null
    inkType: string | null    // can be null
    image: string | null      // can be null
    createdDate: string
    createdBy: string
    lastModifiedDate: string | null
    lastModifiedBy: string | null
}

// matches MasterItemRequestDTO (the image is sent separately as a file)
export type MasterItemRequest = {
    code: string
    itemName: string
    itemType: ItemType
    family: string
    color: string | null
    inkType: string | null
}