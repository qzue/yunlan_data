package com.yunlan.data.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunlan.analysis.engine.DimNameService;
import com.yunlan.data.entity.DataImportTask;
import com.yunlan.data.mapper.ImportCrudMapper;
import com.yunlan.data.mapper.ImportErrorMapper;
import com.yunlan.data.mapper.ImportMapper;
import com.yunlan.system.mapper.CommonMapper;
import com.yunlan.common.datapermission.DataPermissionService;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ImportServiceTransactionTest {

    @Test
    void persistRollsBackAllWritesWhenOneLayerFails() {
        PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
        TransactionStatus transactionStatus = mock(TransactionStatus.class);
        when(transactionManager.getTransaction(any())).thenReturn(transactionStatus);

        ImportService service = new ImportService(
                mock(ImportMapper.class),
                mock(ImportCrudMapper.class),
                mock(ImportErrorMapper.class),
                mock(DimNameService.class),
                mock(SummaryJobService.class),
                new ObjectMapper(),
                transactionManager,
                mock(CommonMapper.class),
                mock(DataPermissionService.class));
        ImportService.RowContext row = new ImportService.RowContext();
        row.bizDate = LocalDate.of(2026, 7, 13);
        row.data.put("orderNo", "TEST-1");

        assertThrows(IllegalStateException.class, () -> service.persist(
                new DataImportTask(),
                List.of(row),
                0,
                batch -> {
                    throw new IllegalStateException("DWD write failed");
                }));

        verify(transactionManager).rollback(transactionStatus);
        verify(transactionManager, never()).commit(transactionStatus);
    }
}
