import { useState } from "react"
import type { Role } from "../roles"
import type {User} from "../../../redux/user/usersSlice.type"
import UserInfo from "./UserInfo"
import ConfirmMessage from "./ConfirmMessage"
// import ConfirmButtonSection from "./ConfirmButtonSection"
import RoleSelection from "./RoleSelection"
import Modal, { ModalFooter } from "../../shared/Modal"


type Props = {
    user: User                // the user being edited
    lockAdminReason?: string         // if set, the Admin checkbox is locked and this text is shown as the reason
    saving: boolean
    onClose: () => void              // called to close the modal (Cancel, X, Escape, click outside)
    onSave: (tickedRolesList: Role[]) => void  // called with the new list of roles (without Operator) when saving
}


const EditRolesModal = ({ user, lockAdminReason, saving ,onClose, onSave }: Props) => {

    // to filter out ROLE_OPERATOR from the user.roles list before editing (Operator is always on and can't be changed)
    const originalRoleList: Role[] = user.roles.filter((role) => role !== "ROLE_OPERATOR")


    // the roles currently ticked in the EditRolesModal checkbox, initial value is the user's existing roles
    const [tickedRoleList, setTickedRoleList] = useState<Role[]>(originalRoleList)


    // true after the admin clicks Save while granting Admin, so we show the warning and ask them to confirm
    const [confirming, setConfirming] = useState(false)


    // // close the EditRolesModal when the Escape key is pressed
    // useEffect(() => {
    //     // runs on every key press; only closes the EditRolesModal when the key is Escape
    //     const onKey = (e: KeyboardEvent) => e.key === "Escape" && onClose()
    //     document.addEventListener("keydown", onKey)
    //     // cleanup: remove the listener when the modal closes, so it doesn't stay active
    //     return () => document.removeEventListener("keydown", onKey)
    // }, [onClose])


    // tick or untick a role checkbox in the EditRolesModal
    const toggleRoleCheckBox = (selectedRole: Role) => {
        // any change cancels a pending confirmation, so the admin re-confirms
        setConfirming(false)

        // updates the list of ticked roles.
        setTickedRoleList((prev) => 
            prev.includes(selectedRole)               // checks if the currently selected role in the checkbox is already in the ticked list (true = it's ticked now, so the user just unticked it)
                ? prev.filter((tickedRole) => tickedRole !== selectedRole)  // keep every role except `selectedRole`, which removes it (returns a new array)
                : [...prev, selectedRole])                // copy the old list and add `selectedRole` at the end (returns a new array)
        }


    // true if the ticked roles differ from the original ones (different length, or a role that wasn't there before)
    // used to disable Save until something actually changes
    const changed = originalRoleList.length !== tickedRoleList.length || tickedRoleList.some((role) => !originalRoleList.includes(role))


    // true only if Admin is ticked now but the user didn't have it before
    const grantingAdmin = tickedRoleList.includes("ROLE_ADMIN") && !originalRoleList.includes("ROLE_ADMIN")


    // runs when Save is clicked
    const submit = () => {
        if (!changed) return  // nothing changed, so do nothing
        if (grantingAdmin && !confirming) {
            setConfirming(true)  // first click: show the confirmation warning and stop here
            return
        }
        onSave(tickedRoleList)  // save (second click when granting Admin, or the first click for other changes)
    }

    return (
        <Modal title="Edit roles" onClose={onClose}>
            <UserInfo user={user} />
            <RoleSelection
                tickedRoleList={tickedRoleList}
                lockAdminReason={lockAdminReason}
                toggleRoleCheckBox={toggleRoleCheckBox}
            />
            {confirming && <ConfirmMessage username={user.name} />}
            <ModalFooter
                onCancel={onClose}
                onConfirm={submit}
                confirmLabel={saving ? "Saving..." : confirming ? "Confirm & save" : "Save"}
                disabled={!changed || saving}
            />
        </Modal>
    )
}

export default EditRolesModal