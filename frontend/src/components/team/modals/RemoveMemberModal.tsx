import Modal, { ModalFooter } from "../../shared/Modal"
import type { TeamMember } from "../../../redux/team/teamSlice.type"

type Props = {
    member: TeamMember
    teamName: string
    saving: boolean
    onClose: () => void
    onConfirm: () => void
}

const RemoveMemberModal = ({ member, teamName, saving, onClose, onConfirm }: Props) => (
    <Modal title="Remove member" size="sm" onClose={onClose}>
        <p className="text-sm text-slate-600">
            Remove <b>{member.name}</b> from <b>{teamName}</b>? Their account and roles are not affected.
        </p>
        <ModalFooter
            onCancel={onClose}
            onConfirm={onConfirm}
            confirmLabel={saving ? "Removing..." : "Confirm"}
            disabled={saving}
            danger
        />
    </Modal>
)

export default RemoveMemberModal