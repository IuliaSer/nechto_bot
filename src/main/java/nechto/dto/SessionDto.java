package nechto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import nechto.enums.CommandStatus;
import nechto.enums.Status;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionDto {

    private Long gameId;

    private boolean gameIsFinished = false;

    private boolean nechtoIsChoosen = false;

    private CommandStatus commandStatus;

    private Status status;

    private List<UserDto> allUsers;

    private List<UserDto> allUsersWithoutNechto;

    private List<UserDto> allContaminated;

    private List<UserDto> allHuman;

    private List<UserDto> currentUsers;

    private List<UserDto> selectedUsers;

    private UserDto selectedFlamethrower;

    private UserDto selectedBurned;

    private UserDto lastContaminatedId;

    private List<UserDto> flamethrower;

    private List<UserDto> burned;

    private Long tableId;

}
