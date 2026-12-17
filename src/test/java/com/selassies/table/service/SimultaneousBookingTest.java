package com.selassies.table.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.selassies.table.dto.ReservationResponse;
import com.selassies.table.dto.ReserveTableRequest;
import com.selassies.table.exception.TableTakenException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SimultaneousBookingTest {

    private static final int REQUESTS = 50;
    private static final LocalDate FAR_FUTURE = LocalDate.of(2999, 12, 24);
    private static final ReserveTableRequest REQUEST = new ReserveTableRequest(
            FAR_FUTURE, LocalTime.of(19, 30), 3, "Yaa Boateng", "0209988776");

    @Autowired
    private TableReservationService service;

    @Autowired
    private ReservationService reservations;

    @Test
    void theSameRequestSentManyTimesAtOnceBooksOnce() throws Exception {
        List<Optional<ReservationResponse>> answers = sendAtOnce(attempt -> "same-key");

        assertThat(answers).hasSize(REQUESTS).containsOnly(answers.getFirst());
        assertThat(reservations.list(FAR_FUTURE)).hasSize(1);
    }

    @Test
    void manyDinersWantingOneTableAtOnceBookItOnce() throws Exception {
        List<Optional<ReservationResponse>> answers = sendAtOnce(attempt -> "diner-" + attempt);

        assertThat(answers.stream().flatMap(Optional::stream)).hasSize(1);
        assertThat(reservations.list(FAR_FUTURE)).hasSize(1);
    }

    private List<Optional<ReservationResponse>> sendAtOnce(IntFunction<String> keyFor)
            throws Exception {
        CyclicBarrier startTogether = new CyclicBarrier(REQUESTS);
        List<Callable<Optional<ReservationResponse>>> attempts = IntStream.range(0, REQUESTS)
                .<Callable<Optional<ReservationResponse>>>mapToObj(attempt -> () -> {
                    startTogether.await();
                    return tryToReserve(keyFor.apply(attempt));
                })
                .toList();
        try (ExecutorService executor = Executors.newFixedThreadPool(REQUESTS)) {
            return executor.invokeAll(attempts).stream().map(Future::resultNow).toList();
        }
    }

    private Optional<ReservationResponse> tryToReserve(String key) {
        try {
            return Optional.of(service.reserve(3L, REQUEST, key));
        } catch (TableTakenException refused) {
            return Optional.empty();
        }
    }
}
