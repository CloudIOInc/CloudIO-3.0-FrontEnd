/*
 * Copyright (c) 2014 - present CloudIO Inc.
 * 440 N. Wolfe Rd., Sunnyvale, CA 94085
 * All rights reserved.
 *
 * This software is the confidential and proprietary information of
 * CloudIO Inc. ("Confidential Information").  You shall not disclose
 * such Confidential Information and shall use it only in accordance
 * with the terms of the license agreement you entered into with CloudIO.
 */

package io.cloudio.client.expression;

import java.util.Date;

import io.cloudio.client.expression.types.BooleanExpression;
import io.cloudio.client.expression.types.Expression;
import io.cloudio.client.expression.types.OperatorExpression;

public class Operators {

  /**
   * Adds an operator to the list of supported operators.
   * 
   * @param operator
   *          The operator to add.
   * @return The previous operator with that name, or <code>null</code> if there
   *         was none.
   */
  public static <T, R> Operator<T, R> addOperator(Operator<T, R> operator) {
    return ExpressionEngine.addOperator(operator);
  }

  private static boolean isNumber(Object val) {
    if (val == null || val instanceof Double) {
      return true;
    }
    if (val instanceof String) {
      try {
        Double d = Double.parseDouble((String) val);
        return true;
      } catch (Throwable e) {
        return false;
      }
    }
    return false;
  }

  private static Double getNumberValue(Object val) {
    if (val == null) {
      return 0d;
    }
    if (val instanceof Double) {
      return (Double) val;
    }
    if (val instanceof String) {
      try {
        Double d = Double.parseDouble((String) val);
        return d;
      } catch (Throwable e) {
        return 0d;
      }
    }
    return 0d;
  }

  private static boolean isEqualNumberString(Object v1, Object v2) {
    if (v1 instanceof Double && v2 instanceof String) {
      try {
        Double d = Double.parseDouble((String) v2);
        return ((Double) v1).doubleValue() == d.doubleValue();
      } catch (Exception e) {
      }
    }
    return false;
  }

  private static boolean isLesserNumberString(Object v1, Object v2) {
    if (v1 instanceof Double && v2 instanceof String) {
      try {
        Double d = Double.parseDouble((String) v2);
        return ((Double) v1).doubleValue() < d.doubleValue();
      } catch (Exception e) {
      }
    }
    return false;
  }

  private static boolean isLesserStringNumber(Object v1, Object v2) {
    if (v1 instanceof String && v2 instanceof Double) {
      try {
        Double d = Double.parseDouble((String) v1);
        return d.doubleValue() < ((Double) v2).doubleValue();
      } catch (Exception e) {
      }
    }
    return false;
  }

  private static boolean isGreaterNumberString(Object v1, Object v2) {
    if (v1 instanceof Double && v2 instanceof String) {
      try {
        Double d = Double.parseDouble((String) v2);
        return ((Double) v1).doubleValue() > d.doubleValue();
      } catch (Exception e) {
      }
    }
    return false;
  }

  private static boolean isGreaterStringNumber(Object v1, Object v2) {
    if (v1 instanceof String && v2 instanceof Double) {
      try {
        Double d = Double.parseDouble((String) v1);
        return d.doubleValue() > ((Double) v2).doubleValue();
      } catch (Exception e) {
      }
    }
    return false;
  }

  public static void init() {

    addOperator(new Operator<Object, Object>("+", 20, true) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        if (v1 instanceof Double && v2 instanceof Double) {
          return (Double) v1 + (Double) v2;
        } else if (v1 instanceof String && v2 instanceof String) {
          return Util.stripQuotes((String) v1) + Util.stripQuotes((String) v2);
        } else if (v1 == null && v2 == null) {
          return null;
        } else if (v1 instanceof Date && v2 instanceof Double) {
          ((Date) v1).setDate(((Date) v1).getDate() + ((Double) v2).intValue());
          return v1;
        } else if (v2 instanceof Date && v1 instanceof Double) {
          ((Date) v2).setDate(((Date) v2).getDate() + ((Double) v1).intValue());
          return v2;
        } else {
          if (isNumber(v1) && isNumber(v2)) {
            return getNumberValue(v1) + getNumberValue(v2);
          }
          return Util.getStringValue(v1) + Util.getStringValue(v2);
        }
      }
    });
    addOperator(new DeferredOperator<Expression, Expression>("?", 1, true) {
      @Override
      public Expression eval(Expression v1, Expression v2, IContext context) {
        Object left = v1.eval(context);
        if (!(v2 instanceof OperatorExpression)) {
          throw new ExpressionException("Unexpected ? at position " + v2.getToken().getPos());
        }
        OperatorExpression ex2 = (OperatorExpression) v2;
        if (left instanceof Boolean && (Boolean) left) {
          return ex2.getLeftOperand();
        } else {
          return ex2.getRightOperand();
        }
      }
    });
    addOperator(new Operator<Object, Object>(";", 0, true) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        return v2;
      }
    });
    addOperator(new DeferredOperator<Expression, Expression>(":", 2, true) {
      @Override
      public Expression eval(Expression v1, Expression v2, IContext context) {
        throw new ExpressionException("Cannot eval :");
      }
    });
    addOperator(new Operator<Object, Object>("-", 20, true) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        if (v1 == null || v2 == null) {
          return null;
        }
        if (v1 instanceof Number && v2 instanceof Number) {
          return ((Number) v1).doubleValue() - ((Number) v2).doubleValue();
        } else if (v1 instanceof Date && v2 instanceof Date) {
          return ((Date) v1).getTime() - ((Date) v2).getTime();
        }
        throw new ExpressionException("Invalid parameters passed " + v1 + " - " + v2 + ". Must be number or date!");
      }
    });
    addOperator(new Operator<Double, Double>("*", 30, true) {
      @Override
      public Double eval(Double v1, Double v2, IContext context) {
        if (v1 == null || v2 == null) {
          return null;
        }
        return v1 * v2;
      }
    });
    addOperator(new Operator<Double, Double>("/", 30, true) {
      @Override
      public Double eval(Double v1, Double v2, IContext context) {
        if (v1 == null || v2 == null) {
          return null;
        }
        return v1 / v2;
      }
    });
    addOperator(new Operator<Double, Double>("%", 30, true) {
      @Override
      public Double eval(Double v1, Double v2, IContext context) {
        if (v1 == null || v2 == null) {
          return null;
        }
        return v1 % v2;
      }
    });
    addOperator(new Operator<Boolean, Boolean>("&&", 4, false) {
      @Override
      public Boolean eval(Boolean v1, Boolean v2, IContext context) {
        if (v1 == null || v2 == null) {
          return false;
        }
        return v1 && v2;
      }
    });

    addOperator(new DeferredOperator<Expression, Object>("||", 2, false) {
      @Override
      public Object eval(Expression v1, Expression v2, IContext context) {
        Object v1Obj = v1.eval(context);
        if (v1Obj == null || (v1Obj instanceof Boolean && !(Boolean) v1Obj)) {
          // return true so we don't evaluate v1 again
          return v2;
        } else {
          return v1Obj;
        }
      }
    });

    addOperator(new Operator<Object, Object>(">", 10, false) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        if (v1 == null || v2 == null) {
          return false;
        }
        if (v1 instanceof Double && v2 instanceof Double) {
          return ((Double) v1).doubleValue() > ((Double) v2).doubleValue();
        } else if (v1 instanceof Date && v2 instanceof Date) {
          return ((Date) v1).getTime() > ((Date) v2).getTime();
        } else if (isGreaterNumberString(v1, v2) || isGreaterStringNumber(v1, v2)) {
          return true;
        } else {
          return false;
        }
      }
    });

    addOperator(new Operator<Object, Object>(">=", 10, false) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        if (v1 == null || v2 == null) {
          return false;
        }
        if (v1 instanceof Double && v2 instanceof Double) {
          return ((Double) v1).doubleValue() >= ((Double) v2).doubleValue();
        } else if (v1 instanceof Date && v2 instanceof Date) {
          return ((Date) v1).getTime() >= ((Date) v2).getTime();
        } else if (isGreaterNumberString(v1, v2) || isGreaterStringNumber(v1, v2)
                || isEqualNumberString(v1, v2) || isEqualNumberString(v2, v1)) {
          return true;
        } else {
          return false;
        }
      }
    });

    addOperator(new Operator<Object, Object>("<", 10, false) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        if (v1 == null || v2 == null) {
          return false;
        }
        if (v1 instanceof Double && v2 instanceof Double) {
          return ((Double) v1).doubleValue() < ((Double) v2).doubleValue();
        } else if (v1 instanceof Date && v2 instanceof Date) {
          return ((Date) v1).getTime() < ((Date) v2).getTime();
        } else if (isLesserNumberString(v1, v2) || isLesserStringNumber(v1, v2)) {
          return true;
        } else {
          return false;
        }
      }
    });

    addOperator(new Operator<Object, Object>("<=", 10, false) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        if (v1 == null || v2 == null) {
          return false;
        }
        if (v1 instanceof Double && v2 instanceof Double) {
          return ((Double) v1).doubleValue() <= ((Double) v2).doubleValue();
        } else if (v1 instanceof Date && v2 instanceof Date) {
          return ((Date) v1).getTime() <= ((Date) v2).getTime();
        } else if (isLesserNumberString(v1, v2) || isLesserStringNumber(v1, v2)
                || isEqualNumberString(v1, v2) || isEqualNumberString(v2, v1)) {
          return true;
        } else {
          return false;
        }
      }
    });
    addOperator(new Operator<Object, Object>("==", 7, false) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        if (v1 == v2) {
          return true;
        } else if (v1 == null || v2 == null) {
          return false;
        } else if (isEqualNumberString(v1, v2) || isEqualNumberString(v2, v1)) {
          return true;
        } else {
          return v1.equals(v2);
        }
      }
    });
    addOperator(new Operator<Object, Object>("=", 7, false) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        if (v1 instanceof String && ExpressionEngine.hasVariable((String) v1)) {
          ExpressionEngine.addVariable((String) v1, v2);
        }
        return v2;
      }
    });
    addOperator(new Operator<Object, Object>("!=", 7, false) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        return !(Boolean) ExpressionEngine.getOperator("==").eval(v1, v2, context);
      }
    });
    addOperator(new Operator<Object, Object>("<>", 7, false) {
      @Override
      public Object eval(Object v1, Object v2, IContext context) {
        return !(Boolean) ExpressionEngine.getOperator("==").eval(v1, v2, context);
      }
    });
  }
}
