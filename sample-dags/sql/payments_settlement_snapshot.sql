select
    settlement_date,
    payment_provider,
    currency,
    sum(settlement_amount) as total_settlement_amount,
    count(distinct payment_id) as payments_count
from finance.fact_payment_settlements
where settlement_date = current_date - interval '1 day'
group by 1, 2, 3;
