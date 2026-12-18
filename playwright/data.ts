// test user
const PW = process.env.PW ?? ''
const testUser = [
    {
        user: "Admin & Engineer",
        email: process.env.ADMIN_ENGR_EMAIL ?? '',
        pw: process.env.ADMIN_ENGR_PW ?? '',
        storageState: "auth/.auth/admin_engr.json",
    },
    {
        user: "Oven Manager",
        email: process.env.OVEN_MANAGER_EMAIL ?? '',
        pw: process.env.VEN_MANAGER_PW ?? '',
        storageState: "auth/.auth/oven_manager.json",
    }

]

const baseUrl = "http://localhost:5175/"

export {
    PW, testUser, baseUrl
}