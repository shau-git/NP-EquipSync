package NP_FYP.EquipSync.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    ITEM_CODE_EXISTS("ITEM_CODE_EXISTS", "Item with code %s already exist", HttpStatus.CONFLICT),
    ITEM_NOT_FOUND("ITEM_NOT_FOUND","Item not found with id %s", HttpStatus.NOT_FOUND),
    ACCESS_DENIED("ACCESS_DENIED","Access denied: only users with %s can perform this action", HttpStatus.FORBIDDEN),
    INTERNAL_EXCEPTION("INTERNAL_EXCEPTION", "Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR),
    LAST_ADMIN_CANNOT_BE_REMOVED("LAST_ADMIN_CANNOT_BE_REMOVED", "Cannot remove the last administrator. The system must have at least one active administrator.", HttpStatus.BAD_REQUEST),
    PATH_NOT_FOUND("PATH_NOT_FOUND", "Path does not exist", HttpStatus.NOT_FOUND),
    ROLE_ALREADY_ASSIGNED("ROLE_ALREADY_ASSIGNED", "User already has role %s", HttpStatus.CONFLICT),
    ROLE_OPERATOR_CANNOT_BE_REMOVED("ROLE_OPERATOR_CANNOT_BE_REMOVED", "Role operator cannot be removed.", HttpStatus.BAD_REQUEST),
    ROLE_NOT_ASSIGNED("ROLE_NOT_ASSIGNED", "User does not have role %s",HttpStatus.BAD_REQUEST),
    ROLE_NOT_FOUND("ROLE_NOT_FOUND", "Role not found: %s", HttpStatus.NOT_FOUND),
    TEAM_ID_NOT_FOUND("TEAM_ID_NOT_FOUND", "Team not found with id %s", HttpStatus.NOT_FOUND),
    TEAM_NAME_NOT_FOUND("TEAM_NAME_NOT_FOUND", "Team not found with name: %s", HttpStatus.NOT_FOUND),
    TEAM_NAME_ALREADY_EXISTS("TEAM_NAME_ALREADY_EXISTS", "Team already exists with name: %s", HttpStatus.CONFLICT),
    TEAM_MEMBER_ALREADY_EXISTS("TEAM_MEMBER_ALREADY_EXISTS","User %s (user_id: %s) already exists in Team %s (team_id: %s)" , HttpStatus.CONFLICT),
    TEAM_MEMBER_NOT_EXISTS("TEAM_MEMBER_NOT_EXISTS","%s (user_id: %s) is not in Team %s" , HttpStatus.BAD_REQUEST),
    UsernameNotFound("UsernameNotFound", "Username not found", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND("USER_NOT_FOUND", "User not found with id %s", HttpStatus.NOT_FOUND);



    private final String code;
    private final String defaultMessage;
    private final HttpStatus status;

    // constructor
    ErrorCode(
            final String code,
            final String defaultMessage,
            final HttpStatus status
    ) {
        this.code = code;
        this.defaultMessage = defaultMessage;
        this.status = status;
    }
}
