package sadnex.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PointDto {
    @NotNull(message = "X is required")
    @DecimalMin(value = "-5.0", message = "X must be a number between -5 to 5")
    @DecimalMax(value = "5.0", message = "X must be a number between -5 to 5")
    private BigDecimal x;

    @NotNull(message = "Y is required")
    @DecimalMin(value = "-5.0", message = "Y must be a number between -5 to 5")
    @DecimalMax(value = "5.0", message = "Y must be a number between -5 to 5")
    private BigDecimal y;

    @NotNull(message = "R is required")
    @Min(value = 0, message = "R must be positive")
    @Max(value = 5, message = "R must be an integer from 1 to 5")
    private BigInteger r;
}