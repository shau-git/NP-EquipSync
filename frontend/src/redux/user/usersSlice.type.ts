import type {Role} from "../../components/role/roles"

interface User  {
    userId: number;
    name: string;
    email: string;
    roles: Role[]
}

export type {
    User
}