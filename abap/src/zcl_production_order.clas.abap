CLASS zcl_production_order DEFINITION
  PUBLIC
  FINAL
  CREATE PUBLIC.

  PUBLIC SECTION.

    TYPES:
      BEGIN OF ty_order,
        order_id     TYPE string,
        product_name TYPE string,
        basis_weight TYPE i,
        planned      TYPE i,
        produced     TYPE i,
      END OF ty_order.

    TYPES ty_orders TYPE STANDARD TABLE OF ty_order
      WITH EMPTY KEY.

    "! Returns the list of production orders.
    "! @parameter rt_orders | Production orders
    CLASS-METHODS get_orders
      RETURNING
        VALUE(rt_orders) TYPE ty_orders.

    "! Calculates the remaining production quantity.
    "! Returns zero if the production plan is exceeded.
    "!
    "! @parameter iv_planned   | Planned production quantity
    "! @parameter iv_produced  | Actual production quantity
    "! @parameter rv_remaining | Remaining production quantity
    CLASS-METHODS calculate_remaining
      IMPORTING
        iv_planned          TYPE i
        iv_produced         TYPE i
      RETURNING
        VALUE(rv_remaining) TYPE i.

ENDCLASS.

CLASS zcl_production_order IMPLEMENTATION.
  METHOD get_orders.
    rt_orders = VALUE #(
      ( order_id     = '100045'
        product_name = 'Офсетная бумага'
        basis_weight = 80
        planned      = 120
        produced     = 94 )
      ( order_id     = '100046'
        product_name = 'Офсетная бумага'
        basis_weight = 65
        planned      = 85
        produced     = 85 )
      ( order_id     = '100047'
        product_name = 'Офсетная бумага'
        basis_weight = 120
        planned      = 150
        produced     = 42 ) ).
  ENDMETHOD.

  METHOD calculate_remaining.
    rv_remaining = iv_planned - iv_produced.

    IF rv_remaining < 0.
      rv_remaining = 0.
    ENDIF.
  ENDMETHOD.

ENDCLASS.
