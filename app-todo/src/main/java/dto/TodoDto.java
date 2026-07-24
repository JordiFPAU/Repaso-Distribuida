package dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter@Setter@Builder
public class TodoDto {
    private Long id;
    private String userName;
    private String title;
    private boolean completed;
}
