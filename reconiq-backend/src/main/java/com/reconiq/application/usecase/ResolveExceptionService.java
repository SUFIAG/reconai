package com.reconiq.application.usecase;

import com.reconiq.domain.exception.ExceptionNotFoundException;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.valueobject.ExceptionId;
import com.reconiq.ports.input.ResolveExceptionPort;
import com.reconiq.ports.output.ReconciliationExceptionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Use case: Manage reconciliation exceptions
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResolveExceptionService implements ResolveExceptionPort {

    private final ReconciliationExceptionRepositoryPort exceptionRepositoryPort;

    @Override
    @Transactional(readOnly = true)
    public ReconciliationException getException(ExceptionId id) {
        log.debug("Fetching exception: {}", id.getValue());

        return exceptionRepositoryPort.findById(id)
                .orElseThrow(() -> new ExceptionNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReconciliationException> getOpenExceptions() {
        log.debug("Fetching all open exceptions");

        return exceptionRepositoryPort.findOpen();
    }

    @Override
    @Transactional
    public void assignException(ExceptionId id, String userId) {
        log.info("Assigning exception {} to user {}", id.getValue(), userId);

        ReconciliationException exception = getException(id);
        exception.assignTo(userId);
        exceptionRepositoryPort.save(exception);
    }

    @Override
    @Transactional
    public void resolveException(ExceptionId id, String resolutionNotes) {
        log.info("Resolving exception: {}", id.getValue());

        ReconciliationException exception = getException(id);
        exception.resolve(resolutionNotes);
        exceptionRepositoryPort.save(exception);
    }

    @Override
    @Transactional
    public void dismissException(ExceptionId id, String reason) {
        log.info("Dismissing exception: {}", id.getValue());

        ReconciliationException exception = getException(id);
        exception.dismiss(reason);
        exceptionRepositoryPort.save(exception);
    }

    @Override
    @Transactional
    public void escalateException(ExceptionId id) {
        log.info("Escalating exception: {}", id.getValue());

        ReconciliationException exception = getException(id);
        exception.escalate();
        exceptionRepositoryPort.save(exception);
    }
}