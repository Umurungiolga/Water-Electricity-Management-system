package com.wasac.billing.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Installs database-level routines (Task 6) after Hibernate has created the
 * schema. These are real PostgreSQL objects:
 *
 *  - Trigger function + trigger on INSERT into bills  -> "bill processed" notification.
 *  - Trigger function + trigger on UPDATE of bills     -> "fully paid" notification when status -> PAID.
 *  - A stored PROCEDURE that uses an explicit CURSOR   -> applies late-payment penalties to overdue bills.
 *
 * All statements are idempotent (CREATE OR REPLACE / DROP IF EXISTS) so the
 * app can be restarted safely.
 */
@Component
@Order(1)
@Slf4j
@RequiredArgsConstructor
public class DatabaseRoutineInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        log.info("Installing database routines (triggers + stored procedure with cursor)...");

        jdbcTemplate.execute("""
                ALTER TABLE users
                ADD COLUMN IF NOT EXISTS country_code VARCHAR(8) NOT NULL DEFAULT '+250';
                """);

        // 1) Trigger function: on bill generation, insert a notification.
        jdbcTemplate.execute("""
                CREATE OR REPLACE FUNCTION fn_notify_bill_generated()
                RETURNS TRIGGER AS $$
                DECLARE
                    v_customer_name VARCHAR(255);
                    v_amount        TEXT;
                    v_period        TEXT;
                BEGIN
                    SELECT full_name INTO v_customer_name
                    FROM customers WHERE id = NEW.customer_id;

                    v_amount := trim(to_char(NEW.total_amount, 'FM999999999990.00'));
                    v_period := NEW.billing_month || '/' || NEW.billing_year;

                    INSERT INTO notifications (customer_id, bill_id, message, notification_type, is_read, created_at)
                    VALUES (
                        NEW.customer_id,
                        NEW.id,
                        'Dear ' || v_customer_name || ', Your ' || v_period ||
                        ' utility bill of ' || v_amount || ' FRW has been successfully processed.',
                        'BILL_GENERATED',
                        FALSE,
                        now()
                    );
                    RETURN NEW;
                END;
                $$ LANGUAGE plpgsql;
                """);

        jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_bill_generated ON bills");
        jdbcTemplate.execute("""
                CREATE TRIGGER trg_bill_generated
                AFTER INSERT ON bills
                FOR EACH ROW
                EXECUTE FUNCTION fn_notify_bill_generated();
                """);

        // 2) Trigger function: on full payment (status -> PAID), notify the customer.
        jdbcTemplate.execute("""
                CREATE OR REPLACE FUNCTION fn_notify_bill_paid()
                RETURNS TRIGGER AS $$
                DECLARE
                    v_customer_name VARCHAR(255);
                    v_amount        TEXT;
                    v_period        TEXT;
                BEGIN
                    IF NEW.status = 'PAID' AND OLD.status IS DISTINCT FROM 'PAID' THEN
                        SELECT full_name INTO v_customer_name
                        FROM customers WHERE id = NEW.customer_id;

                        v_amount := trim(to_char(NEW.total_amount, 'FM999999999990.00'));
                        v_period := NEW.billing_month || '/' || NEW.billing_year;

                        INSERT INTO notifications (customer_id, bill_id, message, notification_type, is_read, created_at)
                        VALUES (
                            NEW.customer_id,
                            NEW.id,
                            'Dear ' || v_customer_name || ', Your ' || v_period ||
                            ' utility bill of ' || v_amount || ' FRW has been fully paid. Thank you.',
                            'BILL_PAID',
                            FALSE,
                            now()
                        );
                    END IF;
                    RETURN NEW;
                END;
                $$ LANGUAGE plpgsql;
                """);

        jdbcTemplate.execute("DROP TRIGGER IF EXISTS trg_bill_paid ON bills");
        jdbcTemplate.execute("""
                CREATE TRIGGER trg_bill_paid
                AFTER UPDATE ON bills
                FOR EACH ROW
                EXECUTE FUNCTION fn_notify_bill_paid();
                """);

        // 3) Stored PROCEDURE using an explicit CURSOR: apply late-payment penalties
        //    to every overdue, unpaid bill and flag it OVERDUE.
        jdbcTemplate.execute("""
                CREATE OR REPLACE PROCEDURE sp_apply_late_penalties(p_penalty_rate NUMERIC)
                LANGUAGE plpgsql AS $$
                DECLARE
                    bill_cursor CURSOR FOR
                        SELECT id, total_amount, amount_paid, penalty_amount, outstanding_balance
                        FROM bills
                        WHERE due_date < CURRENT_DATE
                          AND status IN ('APPROVED', 'PARTIALLY_PAID', 'OVERDUE');
                    rec RECORD;
                    v_penalty NUMERIC(14,2);
                BEGIN
                    OPEN bill_cursor;
                    LOOP
                        FETCH bill_cursor INTO rec;
                        EXIT WHEN NOT FOUND;

                        v_penalty := round((rec.total_amount - rec.amount_paid) * p_penalty_rate / 100, 2);

                        UPDATE bills
                        SET penalty_amount      = rec.penalty_amount + v_penalty,
                            total_amount        = rec.total_amount + v_penalty,
                            outstanding_balance = rec.outstanding_balance + v_penalty,
                            status              = 'OVERDUE'
                        WHERE id = rec.id;
                    END LOOP;
                    CLOSE bill_cursor;
                END;
                $$;
                """);

        log.info("Database routines installed: triggers [trg_bill_generated, trg_bill_paid], "
                + "procedure [sp_apply_late_penalties].");
    }
}
