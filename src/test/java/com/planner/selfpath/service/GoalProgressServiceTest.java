package com.planner.selfpath.service;

import com.planner.selfpath.repository.GoalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalProgressServiceTest {

    @Mock
    private GoalRepository goalRepository;
    @Mock
    private TransactionTemplate serializableTransactionTemplate;

    @Test
    void returnsProgressFromSerializableTransaction() {
        when(serializableTransactionTemplate.execute(any())).thenReturn(80);

        GoalProgressService service = new GoalProgressService(
                goalRepository, serializableTransactionTemplate);
        assertEquals(80, service.changeProgressWithRetry(1L, 10));
    }

    @Test
    void retriesAfterConflict() {
        when(serializableTransactionTemplate.execute(any()))
                .thenThrow(new PessimisticLockingFailureException("SSI conflict"))
                .thenReturn(42);

        GoalProgressService service = new GoalProgressService(
                goalRepository, serializableTransactionTemplate);
        assertEquals(42, service.changeProgressWithRetry(1L, 5));
        verify(serializableTransactionTemplate, times(2)).execute(any());
    }
}
