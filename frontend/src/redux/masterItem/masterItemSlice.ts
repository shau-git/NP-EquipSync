import {createSlice } from "@reduxjs/toolkit"
import { apiThunk, request, GENERIC_ERROR, type LoadStatus} from "../api"
import { logoutUser } from "../auth/authSlice";
import type { MasterItem, MasterItemRequest } from "./masterItem.type"



// -------------------------------- Types & data -------------------------------- 
type MasterItemState = {
    items: MasterItem[]
    status: LoadStatus
    error: string | null
    saving: boolean // true while a create is in flight
}

interface CreateMasterItemReturned {
    masterItem: MasterItem; 
    message: string
}

//  ------------------------------------- initial state -------------------------------------
const initialState: MasterItemState = { items: [], status: "idle", error: null, saving: false }



// -------------------------------------  Action -------------------------------------

// backend controller expects multipart: a JSON part named "data" and an optional file part named "file"
const buildForm = (data: MasterItemRequest, file: File | null) => {
    const form = new FormData()
    // the Blob with type application/json is required, otherwise Spring replies 415
    form.append("data", new Blob([JSON.stringify(data)], { type: "application/json" }))
    if (file) form.append("file", file)
    return form
}


// GET
export const fetchMasterItems = apiThunk<MasterItem[]>("masterItem/fetchAll", () =>
    request<MasterItem[]>("/api/masterItem")
)


// CREATE , backend controller expects multipart: a JSON part named "data" and an optional file part named "file"
export const createMasterItem = apiThunk<CreateMasterItemReturned, { data: MasterItemRequest; file: File | null }>(
    "masterItem/create",
    async ({ data, file }) => {
        // const form = new FormData()
        // // the Blob with type application/json is required, otherwise Spring replies 415
        // form.append("data", new Blob([JSON.stringify(data)], { type: "application/json" }))
        // if (file) form.append("file", file)
        // const response = await request<CreateMasterItemReturned>("/api/masterItem", { method: "POST", body: form })
        const response = await request<CreateMasterItemReturned>("/api/masterItem", { method: "POST", body: buildForm(data, file) })
        return { masterItem: response.masterItem, message: response.message }
    }
)


// PUT
export const updateMasterItem = apiThunk< CreateMasterItemReturned,   { id: number; data: MasterItemRequest; file: File | null }>(
    "masterItem/update", 
    async ({ id, data, file }) => {
        const response = await request<CreateMasterItemReturned>(`/api/masterItem/${id}`, { method: "PUT", body: buildForm(data, file) })
        return { masterItem: response.masterItem, message: response.message }
    }
)


//  DELETE returns the id so the reducer can remove it
export const deleteMasterItem = apiThunk<{message: string, itemId: number}, number>("masterItem/delete", async (id) => {
    const response = await request<{message: string}>(`/api/masterItem/${id}`, { method: "DELETE" })
    return {message: response.message, itemId: id}
})

// ------------------------------------- slice -------------------------------------
const masterItemSlice = createSlice({
    name: "masterItem",
    initialState,
    reducers: {},
    extraReducers: (builder) => {
        builder
            .addCase(fetchMasterItems.pending, (state) => {
                state.status = "loading"
                state.error = null
            })
            .addCase(fetchMasterItems.fulfilled, (state, action) => {
                state.status = "succeeded"
                state.items = action.payload
            })
            .addCase(fetchMasterItems.rejected, (state, action) => {
                state.status = "failed"
                state.error = action.payload ?? GENERIC_ERROR
            })
            // .addCase(createMasterItem.pending, (state) => {
            //     state.saving = true
            // })
            .addCase(createMasterItem.fulfilled, (state, action) => {
                //state.saving = false
                state.items.unshift(action.payload.masterItem) // newest first
            })
            // .addCase(createMasterItem.rejected, (state) => {
            //     state.saving = false
            // })
            .addCase(updateMasterItem.fulfilled, (state, action) => {
                const updatedMasterItem = action.payload.masterItem
                const deletedMasterItemIndex = state.items.findIndex((item) => item.itemId === updatedMasterItem.itemId)
                if (deletedMasterItemIndex !== -1) state.items[deletedMasterItemIndex] = updatedMasterItem // use the server's version
            })
            .addCase(deleteMasterItem.fulfilled, (state, action) => {
                state.items = state.items.filter((item) => item.itemId !== action.payload.itemId)
            })
            .addCase(logoutUser.fulfilled, () => initialState)
            // `saving` handled once for all three actions (matchers must come last)
            .addMatcher(
                (action) => /^masterItem\/(create|update|delete)\/pending$/.test(action.type),
                (state) => {
                    state.saving = true
                }
            )
            .addMatcher(
                (action) => /^masterItem\/(create|update|delete)\/(fulfilled|rejected)$/.test(action.type),
                (state) => {
                    state.saving = false
                }
            )
    },
})

export default masterItemSlice.reducer