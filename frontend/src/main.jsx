import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import axios from 'axios';
import {
  AlertTriangle,
  ArrowDownCircle,
  ArrowUpCircle,
  Download,
  PiggyBank,
  Plus,
  Trash2,
} from 'lucide-react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import './styles.css';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
});

const now = new Date();
const currentYear = now.getFullYear();
const currentMonth = now.getMonth() + 1;
const chartColors = ['#2563eb', '#16a34a', '#f59e0b', '#dc2626', '#7c3aed', '#0f766e', '#db2777'];

function currency(value) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
  }).format(Number(value || 0));
}

function App() {
  const [year, setYear] = useState(currentYear);
  const [month, setMonth] = useState(currentMonth);
  const [report, setReport] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [budgets, setBudgets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [transactionForm, setTransactionForm] = useState({
    type: 'EXPENSE',
    category: '',
    amount: '',
    transactionDate: now.toISOString().slice(0, 10),
    description: '',
  });
  const [budgetForm, setBudgetForm] = useState({
    category: '',
    limitAmount: '',
  });

  const reportUrl = `/reports/monthly?year=${year}&month=${month}`;

  async function loadData() {
    setLoading(true);
    setError('');
    try {
      const [reportResponse, transactionResponse, budgetResponse] = await Promise.all([
        api.get(reportUrl),
        api.get('/transactions'),
        api.get('/budgets'),
      ]);
      setReport(reportResponse.data);
      setTransactions(transactionResponse.data);
      setBudgets(budgetResponse.data);
    } catch (requestError) {
      setError('Could not connect to the backend. Check that Spring Boot and MySQL are running.');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, [year, month]);

  const monthlyBudgets = useMemo(
    () => budgets.filter((budget) => budget.year === Number(year) && budget.month === Number(month)),
    [budgets, year, month],
  );

  async function submitTransaction(event) {
    event.preventDefault();
    await api.post('/transactions', {
      ...transactionForm,
      amount: Number(transactionForm.amount),
    });
    setTransactionForm({
      type: transactionForm.type,
      category: '',
      amount: '',
      transactionDate: now.toISOString().slice(0, 10),
      description: '',
    });
    loadData();
  }

  async function submitBudget(event) {
    event.preventDefault();
    await api.post('/budgets', {
      ...budgetForm,
      limitAmount: Number(budgetForm.limitAmount),
      month: Number(month),
      year: Number(year),
    });
    setBudgetForm({ category: '', limitAmount: '' });
    loadData();
  }

  async function removeTransaction(id) {
    await api.delete(`/transactions/${id}`);
    loadData();
  }

  async function removeBudget(id) {
    await api.delete(`/budgets/${id}`);
    loadData();
  }

  function downloadPdf() {
    window.location.href = `http://localhost:8080/api/reports/monthly/pdf?year=${year}&month=${month}`;
  }

  const expenseChart = report?.expenseByCategory || [];
  const incomeChart = report?.incomeByCategory || [];

  return (
    <main className="app-shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">Personal finance tracker</p>
          <h1>Money Dashboard</h1>
        </div>
        <div className="period-controls">
          <select value={month} onChange={(event) => setMonth(Number(event.target.value))}>
            {Array.from({ length: 12 }, (_, index) => (
              <option key={index + 1} value={index + 1}>
                {new Date(2026, index, 1).toLocaleString('en-US', { month: 'long' })}
              </option>
            ))}
          </select>
          <input value={year} type="number" min="2000" onChange={(event) => setYear(Number(event.target.value))} />
          <button className="icon-button primary" onClick={downloadPdf} title="Download PDF report">
            <Download size={18} />
          </button>
        </div>
      </header>

      {error && <div className="banner">{error}</div>}
      {loading && <div className="banner subtle">Loading your latest numbers...</div>}

      <section className="summary-grid">
        <SummaryCard icon={<ArrowUpCircle />} label="Income" value={currency(report?.totalIncome)} tone="income" />
        <SummaryCard icon={<ArrowDownCircle />} label="Expenses" value={currency(report?.totalExpense)} tone="expense" />
        <SummaryCard icon={<PiggyBank />} label="Savings" value={currency(report?.netSavings)} tone="savings" />
        <SummaryCard icon={<AlertTriangle />} label="Budget alerts" value={report?.budgetAlerts?.filter((alert) => alert.exceeded).length || 0} tone="alert" />
      </section>

      <section className="content-grid">
        <div className="panel">
          <div className="panel-title">
            <h2>Add transaction</h2>
          </div>
          <form onSubmit={submitTransaction} className="form-grid">
            <select value={transactionForm.type} onChange={(event) => setTransactionForm({ ...transactionForm, type: event.target.value })}>
              <option value="EXPENSE">Expense</option>
              <option value="INCOME">Income</option>
            </select>
            <input required placeholder="Category" value={transactionForm.category} onChange={(event) => setTransactionForm({ ...transactionForm, category: event.target.value })} />
            <input required type="number" min="0.01" step="0.01" placeholder="Amount" value={transactionForm.amount} onChange={(event) => setTransactionForm({ ...transactionForm, amount: event.target.value })} />
            <input required type="date" value={transactionForm.transactionDate} onChange={(event) => setTransactionForm({ ...transactionForm, transactionDate: event.target.value })} />
            <input className="wide" placeholder="Description" value={transactionForm.description} onChange={(event) => setTransactionForm({ ...transactionForm, description: event.target.value })} />
            <button className="wide primary action" type="submit">
              <Plus size={18} /> Add transaction
            </button>
          </form>
        </div>

        <div className="panel">
          <div className="panel-title">
            <h2>Set budget</h2>
          </div>
          <form onSubmit={submitBudget} className="form-grid">
            <input required placeholder="Category" value={budgetForm.category} onChange={(event) => setBudgetForm({ ...budgetForm, category: event.target.value })} />
            <input required type="number" min="0.01" step="0.01" placeholder="Monthly limit" value={budgetForm.limitAmount} onChange={(event) => setBudgetForm({ ...budgetForm, limitAmount: event.target.value })} />
            <button className="wide primary action" type="submit">
              <Plus size={18} /> Save budget
            </button>
          </form>
          <div className="budget-list">
            {monthlyBudgets.map((budget) => (
              <div className="budget-row" key={budget.id}>
                <span>{budget.category}</span>
                <strong>{currency(budget.limitAmount)}</strong>
                <button className="icon-button" onClick={() => removeBudget(budget.id)} title="Delete budget">
                  <Trash2 size={16} />
                </button>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="charts-grid">
        <ChartPanel title="Expense breakdown">
          <ResponsiveContainer width="100%" height={280}>
            <PieChart>
              <Pie data={expenseChart} dataKey="total" nameKey="category" outerRadius={105} label>
                {expenseChart.map((_, index) => (
                  <Cell key={index} fill={chartColors[index % chartColors.length]} />
                ))}
              </Pie>
              <Tooltip formatter={(value) => currency(value)} />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        </ChartPanel>

        <ChartPanel title="Income vs expenses">
          <ResponsiveContainer width="100%" height={280}>
            <BarChart data={[
              { name: 'Income', value: Number(report?.totalIncome || 0) },
              { name: 'Expense', value: Number(report?.totalExpense || 0) },
              { name: 'Savings', value: Number(report?.netSavings || 0) },
            ]}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" />
              <YAxis />
              <Tooltip formatter={(value) => currency(value)} />
              <Bar dataKey="value" fill="#2563eb" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </ChartPanel>

        <ChartPanel title="Income categories">
          <ResponsiveContainer width="100%" height={280}>
            <PieChart>
              <Pie data={incomeChart} dataKey="total" nameKey="category" innerRadius={55} outerRadius={105} label>
                {incomeChart.map((_, index) => (
                  <Cell key={index} fill={chartColors[(index + 2) % chartColors.length]} />
                ))}
              </Pie>
              <Tooltip formatter={(value) => currency(value)} />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        </ChartPanel>
      </section>

      <section className="content-grid lower">
        <div className="panel">
          <div className="panel-title">
            <h2>Budget alerts</h2>
          </div>
          <div className="alert-list">
            {(report?.budgetAlerts || []).map((alert) => (
              <div className={`alert-row ${alert.exceeded ? 'danger' : ''}`} key={alert.category}>
                <div>
                  <strong>{alert.category}</strong>
                  <span>{currency(alert.spentAmount)} of {currency(alert.limitAmount)}</span>
                </div>
                <div className="meter">
                  <span style={{ width: `${Math.min(alert.usagePercent, 100)}%` }} />
                </div>
                <b>{Math.round(alert.usagePercent)}%</b>
              </div>
            ))}
            {!report?.budgetAlerts?.length && <p className="empty">No budget alerts for this month.</p>}
          </div>
        </div>

        <div className="panel table-panel">
          <div className="panel-title">
            <h2>Recent transactions</h2>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Type</th>
                  <th>Category</th>
                  <th>Amount</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {transactions.slice(0, 12).map((transaction) => (
                  <tr key={transaction.id}>
                    <td>{transaction.transactionDate}</td>
                    <td><span className={`pill ${transaction.type.toLowerCase()}`}>{transaction.type}</span></td>
                    <td>{transaction.category}</td>
                    <td>{currency(transaction.amount)}</td>
                    <td>
                      <button className="icon-button" onClick={() => removeTransaction(transaction.id)} title="Delete transaction">
                        <Trash2 size={15} />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </main>
  );
}

function SummaryCard({ icon, label, value, tone }) {
  return (
    <div className={`summary-card ${tone}`}>
      <div className="summary-icon">{icon}</div>
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

function ChartPanel({ title, children }) {
  return (
    <div className="panel chart-panel">
      <div className="panel-title">
        <h2>{title}</h2>
      </div>
      {children}
    </div>
  );
}

createRoot(document.getElementById('root')).render(<App />);
