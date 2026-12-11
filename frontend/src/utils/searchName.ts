// checks whether a user matches what was typed in a search box
// query = the text typed, name/email = the user's fields
export const matchesSearch = (query: string, name: string, email: string): boolean => {
    // lowercase + trim, so capitals and extra spaces don't affect matching
    const q = query.trim().toLowerCase()

    // nothing typed: every user matches, so the full list is shown
    if (!q) return true

    // if the query contains "@", the user is searching the whole email, so use all of it.
    // otherwise use only the part before "@" (e.g. "madara" from "madara@gmail.com"),
    // so letters in "gmail.com" don't make every row match
    const emailPart = q.includes("@") ? email : email.split("@")[0]

    // match if the query appears in the name OR in the chosen part of the email
    return name.toLowerCase().includes(q) || emailPart.toLowerCase().includes(q)
}