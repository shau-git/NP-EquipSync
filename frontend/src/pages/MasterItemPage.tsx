import { useEffect, useMemo, useState } from "react"
import { toast } from "react-toastify"
import { useAppDispatch, useAppSelector } from "../redux/hooks"
import {
  createMasterItem, deleteMasterItem, fetchMasterItems, updateMasterItem,
} from "../redux/masterItem/masterItemSlice"
import TableContainer from "../components/shared/TableContainer"
import LoadingScreen from "../components/shared/LoadingScreen"
import EmptyState from "../components/shared/EmptyState"
import SearchInput from "../components/shared/SearchInput"
import MasterItemHeader from "../components/masterItem/MasterItemHeader"
import ItemFormModal from "../components/masterItem/modal/ItemFormModal"
import DeleteItemModal from "../components/masterItem/modal/DeleteItemModal"
import ItemActions from "../components/masterItem/ItemActions"
import masterItemColumns from "../components/masterItem/masterItemColumns"
import { checkPermission } from "../utils/permissions"
import type { MasterItem, MasterItemRequest } from "../redux/masterItem/masterItem.type"

// which form modal is open: none, add, or edit a specific item
type FormTarget = { mode: "create" } | { mode: "edit"; item: MasterItem } | null

export default function MasterItemPage() {
	const dispatch = useAppDispatch()
	const { user: me } = useAppSelector((state) => state.auth)
	const { items, status, error, saving } = useAppSelector((state) => state.masterItem)

	const [search, setSearch] = useState("")
	const [formTarget, setFormTarget] = useState<FormTarget>(null)      // add / edit modal
	const [deleting, setDeleting] = useState<MasterItem | null>(null)   // item waiting for delete confirmation

	const canCreate = checkPermission("createMasterItems", me?.roles)
	const canManage = checkPermission("editMasterItems", me?.roles)

	// load items when the page opens
	useEffect(() => {
		dispatch(fetchMasterItems())
	}, [dispatch])

	// toast if loading failed
	useEffect(() => {
		if (status === "failed" && error) toast.error(error)
	}, [status, error])

	// search by code, name, type or family
	const filtered = useMemo(() => {
		const query = search.trim().toLowerCase()
		if (!query) return items
		return items.filter((item) =>
			[item.code, item.itemName, item.itemType, item.family].some((v) => v?.toLowerCase().includes(query))
		)
	}, [items, search])

	// runs when the form modal is submitted: add or edit, depending on which one is open
	const handleSubmit = async (data: MasterItemRequest, file: File | null) => {
		if (!formTarget) return

		if (formTarget.mode === "create") {
			const result = await dispatch(createMasterItem({ data, file }))
			if (createMasterItem.fulfilled.match(result)) {
				toast.success(result.payload.message)
				setFormTarget(null)
			} else {
				toast.error(result.payload?? "Failed to add item");
			}
		} else {
			const result = await dispatch(updateMasterItem({ id: formTarget.item.itemId, data, file }))
			if (updateMasterItem.fulfilled.match(result)) {
				toast.success(result.payload.message)
				setFormTarget(null)
			} else {
				toast.error(result.payload ?? "Failed to update item")
			}
		}
	}

	// runs when Delete is confirmed
	const handleDelete = async () => {
		if (!deleting) return
		const result = await dispatch(deleteMasterItem(deleting.itemId))
		if (deleteMasterItem.fulfilled.match(result)) {
			toast.success(result.payload.message)
			setDeleting(null)
		} else {
			toast.error(result.payload ?? "Failed to delete item")
		}
	}

	return (
		<>
			<MasterItemHeader canManage={canCreate} onCreate={() => setFormTarget({ mode: "create" })} />
			<SearchInput value={search} onChange={setSearch} placeholder="Search code, name, type or family" input_id="Search-MasterItem"/>

			{status === "loading" && <LoadingScreen fullScreen={false} text="Loading items..." />}

			{status === "succeeded" &&
				(filtered.length === 0 ? (
					<EmptyState text={search ? "No items match your search" : "No items yet"} />
				) : (
					<TableContainer
						rows={filtered}
						columns={masterItemColumns}
						customRowKey="item-"
						showActions={canManage}
						renderActions={(item) => (
						<ItemActions
							onEdit={() => setFormTarget({ mode: "edit", item })}
							onDelete={() => setDeleting(item)}
						/>
						)}
					/>
				)
			)}

			{formTarget && (
				<ItemFormModal
					item={formTarget.mode === "edit" ? formTarget.item : undefined}
					saving={saving}
					onClose={() => setFormTarget(null)}
					onSubmit={handleSubmit}
				/>
			)}

			{deleting && (
				<DeleteItemModal
					item={deleting}
					saving={saving}
					onClose={() => setDeleting(null)}
					onConfirm={handleDelete}
				/>
			)}
		</>
	)
}