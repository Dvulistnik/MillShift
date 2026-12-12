import "./build/_top.mjs";
import { zcl_production_order } from "./build/project/zcl_production_order.clas.mjs";

globalThis.calculateRemaining = async (planned, produced) => {
    const result = await zcl_production_order.calculate_remaining({
        iv_planned: planned,
        iv_produced: produced
    });

    return String(result.get());
};


globalThis.getOrders = async () => {
    const orders = await zcl_production_order.get_orders();

    return JSON.stringify(orders.array().map(row => {
        const order = row.get();

        return {
            orderId: order.order_id.get(),
            productName: order.product_name.get(),
            basisWeight: order.basis_weight.get(),
            planned: order.planned.get(),
            produced: order.produced.get()
        };
    }));
};
