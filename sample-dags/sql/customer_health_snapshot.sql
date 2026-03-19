select
    customer_id,
    max(last_seen_at) as last_seen_at,
    sum(case when churn_risk = 'HIGH' then 1 else 0 end) as high_risk_flags
from analytics.customer_events
group by 1;
