select
    order_date,
    country,
    sum(revenue_amount) as total_revenue,
    count(distinct order_id) as orders_count
from analytics.fct_orders
where order_date >= current_date - interval '7 day'
group by 1, 2;
