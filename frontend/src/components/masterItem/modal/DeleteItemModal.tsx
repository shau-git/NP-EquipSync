import Modal, { ModalFooter } from "../../shared/Modal"
import type { MasterItem } from "../../../redux/masterItem/masterItem.type"

type Props = {
    item: MasterItem
    saving: boolean
    onClose: () => void
    onConfirm: () => void
}

const DeleteItemModal = ({ item, saving, onClose, onConfirm }: Props) => (
    <Modal title="Delete item" size="sm" onClose={onClose}>
        <p className="text-sm text-slate-600">
            Delete <b>{item.itemName}</b> ({item.code})? This can't be undone.
        </p>
        <ModalFooter
            onCancel={onClose}
            onConfirm={onConfirm}
            confirmLabel={saving ? "Deleting..." : "Delete"}
            disabled={saving}
            danger
        />
    </Modal>
)

export default DeleteItemModal