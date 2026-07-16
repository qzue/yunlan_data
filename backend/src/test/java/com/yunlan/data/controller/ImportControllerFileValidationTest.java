package com.yunlan.data.controller;

import com.yunlan.common.exception.BusinessException;
import com.yunlan.data.mapper.ImportCrudMapper;
import com.yunlan.data.mapper.ImportErrorMapper;
import com.yunlan.data.service.ImportService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class ImportControllerFileValidationTest {

    private final ImportController controller = new ImportController(
            mock(ImportService.class), mock(ImportCrudMapper.class), mock(ImportErrorMapper.class));

    @Test
    void acceptsXlsxZipSignature() {
        MockMultipartFile file = new MockMultipartFile("file", "data.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[]{'P', 'K', 3, 4});

        assertDoesNotThrow(() -> controller.validateWorkbook(file));
    }

    @Test
    void rejectsLegacyOrSpoofedWorkbook() {
        MockMultipartFile legacy = new MockMultipartFile("file", "data.xls",
                "application/vnd.ms-excel", new byte[]{'P', 'K'});
        MockMultipartFile spoofed = new MockMultipartFile("file", "data.xlsx",
                "application/octet-stream", new byte[]{1, 2, 3});

        assertThrows(BusinessException.class, () -> controller.validateWorkbook(legacy));
        assertThrows(BusinessException.class, () -> controller.validateWorkbook(spoofed));
    }
}
