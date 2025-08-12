package im.aefryyu.money_management.controller;

import im.aefryyu.money_management.dto.IncomesDTO;
import im.aefryyu.money_management.entity.IncomeEntity;
import im.aefryyu.money_management.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incomes")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<IncomesDTO> addIncomes(@RequestBody IncomesDTO incomes) {
        IncomesDTO savedIncome = incomeService.addIncome(incomes);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedIncome);
    }

    @GetMapping
    public ResponseEntity<List<IncomesDTO>> getAllIncomes() {
        List<IncomesDTO> incomes = incomeService.getAllIncomesForCurrentUser();
        return ResponseEntity.status(HttpStatus.OK).body(incomes);
    }

    @GetMapping("/this-month")
    public ResponseEntity<List<IncomesDTO>> getIncomes(){
        List<IncomesDTO> incomes = incomeService.getCurrentMonthIncomeForCurrentUser();
        return ResponseEntity.ok(incomes);
    }

    @DeleteMapping("/{incomeId}")
    public ResponseEntity<Void> deleteIncome(@PathVariable Long incomeId) {
        incomeService.deleteIncome(incomeId);
        return ResponseEntity.noContent().build();
    }
}
