import { useState } from "react"
import Modal, { ModalFooter } from "../../shared/Modal"
import FormField from "../../shared/form/FormField"
import FormSelect from "../../shared/form/FormSelect"
import ImagePicker from "../ImagePicker"
import {
  COLORS, ITEM_TYPES, type ItemType, type MasterItem, type MasterItemRequest,
} from "../../../redux/masterItem/masterItem.type"

type Props = {
    item?: MasterItem   // given = edit mode, missing = add mode
    saving: boolean
    onClose: () => void
    onSubmit: (data: MasterItemRequest, file: File | null) => void
}

// the form's own type: itemType is "" until the user picks one
type FormState = {
    code: string
    itemName: string
    itemType: ItemType | ""
    family: string
    color: string
    inkType: string
}

const empty: FormState = { code: "", itemName: "", itemType: "", family: "", color: "", inkType: "" }

// starting values: the item's data when editing, blanks when adding
const initialForm = (item?: MasterItem): FormState =>
    item
        ? {
            code: item.code,
            itemName: item.itemName,
            itemType: item.itemType,
            family: item.family,
            color: item.color ?? "",
            inkType: item.inkType ?? "",
        }
        : empty

    const ItemFormModal = ({ item, saving, onClose, onSubmit }: Props) => {
    const isEdit = !!item
    const [form, setForm] = useState<FormState>(() => initialForm(item))
    const [file, setFile] = useState<File | null>(null)

    // updates one field and keeps the rest
    const set = (key: keyof FormState) => (v: string) => setForm((f) => ({ ...f, [key]: v }))

    // color and ink type are only mandatory for Supply items
    const isSupply = form.itemType === "Supply"

    // if the saved color isn't in the list, still offer it so the dropdown doesn't look empty
    const colorOptions: readonly string[] =
        item?.color && !COLORS.some((c) => c === item.color) ? [...COLORS, item.color] : COLORS

    const valid =
        !!form.code.trim() &&
        !!form.itemName.trim() &&
        !!form.itemType &&
        !!form.family.trim() &&
        (!isSupply || (!!form.color.trim() && !!form.inkType.trim()))

    const submit = () => {
        // the itemType check also narrows "" out of the type for TypeScript
        if (!valid || saving || !form.itemType) return
        onSubmit(
            {
                code: form.code.trim(),
                itemName: form.itemName.trim(),
                itemType: form.itemType,
                family: form.family.trim(),
                // empty optional fields are sent as null, not ""
                color: form.color.trim() || null,
                inkType: form.inkType.trim() || null,
            },
            file
        )
    }

    return (
        <Modal title={isEdit ? "Edit item" : "Add item"} onClose={onClose}>
            <div className="space-y-3">
                <FormField autoFocus required label="Code" value={form.code} onChange={set("code")} />
                <FormField required label="Name" value={form.itemName} onChange={set("itemName")} />
                <FormSelect required label="Type" value={form.itemType} options={ITEM_TYPES} onChange={set("itemType")} />
                <FormField required label="Family" value={form.family} onChange={set("family")} />

                {/* asterisks appear only when the type is Supply */}
                <FormSelect
                    allowEmpty
                    required={isSupply}
                    label="Color"
                    value={form.color}
                    options={colorOptions}
                    onChange={set("color")}
                />
                <FormField required={isSupply} label="Ink type" value={form.inkType} onChange={set("inkType")} />
                {isSupply && (
                    <p className="text-xs text-slate-500">Color and ink type are required for Supply items.</p>
                )}

                <ImagePicker file={file} onChange={setFile} currentUrl={item?.image} />
            </div>

            <ModalFooter
                onCancel={onClose}
                onConfirm={submit}
                confirmLabel={saving ? "Saving..." : isEdit ? "Save changes" : "Save"}
                disabled={!valid || saving}
            />
        </Modal>
    )
}

export default ItemFormModal