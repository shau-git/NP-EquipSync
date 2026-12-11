import { type LoadStatus} from "../api"
import type {User} from "../user/usersSlice.type"

type TeamMember  = User & {
  removed: boolean;
};

type TeamMembers = {
    active: TeamMember [],
    removed: TeamMember []
}

type Team = {
    teamId: number,
    name: string,
    createdDate: Date,
    lastModifiedDate: Date | null,
    createdBy: string,
    lastModifiedBy: string | null,
    teamMember: TeamMembers
}

type TeamState = {
    teams: Team[],
    selectedId: number | null // the team shown on the page
    status: LoadStatus // loading state of the member list
    error: string | null
    saving: boolean // true while an add/remove request is in flight
}

export type {Team, TeamMember, TeamMembers, TeamState}